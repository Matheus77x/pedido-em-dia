package br.com.pedidoemdia.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
@Table(name = "pedidos")
public class Pedido {

    private static final String SEM_RESPONSAVEL = "Não informado";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CanalOrigem canalOrigem;

    @Column(nullable = false)
    private LocalDate dataEntrega;

    @Column(length = 1000)
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Situacao situacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPagamento statusPagamento;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorBruto;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal desconto;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPago;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal custoTotal;

    @Column(length = 255)
    private String motivoCancelamento;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemPedido> itens = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<Pagamento> pagamentos = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<HistoricoPedido> historico = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(Cliente cliente, CanalOrigem canalOrigem, LocalDate dataEntrega, BigDecimal desconto,
                  String observacoes, List<ItemPedido> itens, String responsavel) {
        if (cliente == null) {
            throw new IllegalArgumentException("Informe o cliente.");
        }
        validarDataEntrega(dataEntrega);
        this.cliente = cliente;
        this.canalOrigem = canalOrigem == null ? CanalOrigem.OUTRO : canalOrigem;
        this.dataEntrega = dataEntrega;
        this.observacoes = Validacao.opcional(observacoes, "Observações", 1000);
        this.situacao = Situacao.RECEBIDO;
        this.statusPagamento = StatusPagamento.PENDENTE;
        this.valorPago = Dinheiro.ZERO;
        substituirItens(itens);
        aplicarValores(desconto);
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = criadoEm;
        registrar(TipoEvento.CRIACAO, "pedido", null, situacao,
                "Pedido criado via " + this.canalOrigem + " com " + this.itens.size()
                        + " item(ns), total R$ " + valorTotal, responsavel);
    }

    public void alterarDetalhes(LocalDate novaData, BigDecimal novoDesconto, String novasObservacoes,
                                List<ItemPedido> novosItens, String responsavel) {
        if (!situacao.permiteEdicao()) {
            throw new RegraNegocioException(
                    "Detalhes só podem ser alterados antes da produção (situação atual: " + situacao + ").");
        }
        validarDataEntrega(novaData);

        String itensAntes = resumoItens();
        BigDecimal totalAntes = valorTotal;
        BigDecimal descontoAntes = desconto;
        LocalDate dataAntes = dataEntrega;
        String obsAntes = observacoes;

        substituirItens(novosItens);
        aplicarValores(novoDesconto);
        if (valorTotal.compareTo(valorPago) < 0) {
            throw new RegraNegocioException(
                    "O novo total (R$ " + valorTotal + ") ficaria menor que o valor já pago (R$ " + valorPago + ").");
        }
        this.dataEntrega = novaData;
        this.observacoes = Validacao.opcional(novasObservacoes, "Observações", 1000);

        registrarSeMudou("itens", itensAntes, resumoItens(), "Itens do pedido alterados", responsavel);
        registrarSeMudou("dataEntrega", dataAntes, dataEntrega, "Prazo de entrega alterado", responsavel);
        registrarSeMudou("desconto", descontoAntes, desconto, "Desconto alterado", responsavel);
        registrarSeMudou("valorTotal", totalAntes, valorTotal, "Valor total recalculado", responsavel);
        registrarSeMudou("observacoes", obsAntes, observacoes, "Observações alteradas", responsavel);
        atualizarStatusPagamento();
        tocar();
    }

    public void avancarSituacao(Situacao nova, String responsavel, String observacao) {
        if (!situacao.podeIrPara(nova)) {
            throw new RegraNegocioException("Não é permitido mudar de " + situacao + " para " + nova + ".");
        }
        if (nova == Situacao.EM_PRODUCAO) {
            List<String> faltando = materiaisIndisponiveis();
            if (!faltando.isEmpty()) {
                throw new RegraNegocioException("Produção não pode começar: sem estoque de "
                        + String.join(", ", faltando) + ". Use AGUARDANDO_MATERIAL.");
            }
        }
        if (nova == Situacao.ENTREGUE && statusPagamento != StatusPagamento.PAGO) {
            throw new RegraNegocioException(
                    "Pedido não pode ser entregue com saldo em aberto de R$ " + getSaldo() + ".");
        }
        Situacao anterior = situacao;
        situacao = nova;
        String descricao = "Situação alterada para " + nova
                + (observacao == null || observacao.isBlank() ? "" : " - " + observacao.trim());
        registrar(TipoEvento.SITUACAO, "situacao", anterior, nova, descricao, responsavel);
        tocar();
    }

    public void cancelar(String motivo, String responsavel) {
        if (situacao.encerrada()) {
            throw new RegraNegocioException("Pedido " + situacao + " não pode ser cancelado.");
        }
        this.motivoCancelamento = Validacao.texto(motivo, "Motivo do cancelamento", 255);
        Situacao anterior = situacao;
        situacao = Situacao.CANCELADO;
        String descricao = "Pedido cancelado: " + motivoCancelamento
                + (valorPago.signum() > 0 ? " (valor já pago a devolver/negociar: R$ " + valorPago + ")" : "");
        registrar(TipoEvento.CANCELAMENTO, "situacao", anterior, situacao, descricao, responsavel);
        tocar();
    }

    public Pagamento registrarPagamento(BigDecimal valor, FormaPagamento forma, String responsavel,
                                        String observacao) {
        if (situacao == Situacao.CANCELADO) {
            throw new RegraNegocioException("Não é possível registrar pagamento em pedido cancelado.");
        }
        if (!Dinheiro.positivo(valor)) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
        }
        if (forma == null) {
            throw new IllegalArgumentException("Informe a forma de pagamento.");
        }
        BigDecimal valorPagamento = Dinheiro.de(valor);
        if (valorPagamento.compareTo(getSaldo()) > 0) {
            throw new RegraNegocioException(
                    "Pagamento de R$ " + valorPagamento + " maior que o saldo em aberto (R$ " + getSaldo() + ").");
        }

        TipoPagamento tipo;
        if (valorPagamento.compareTo(getSaldo()) == 0) {
            tipo = TipoPagamento.QUITACAO;
        } else if (pagamentos.isEmpty()) {
            tipo = TipoPagamento.SINAL;
        } else {
            tipo = TipoPagamento.PARCIAL;
        }

        Pagamento pagamento = new Pagamento(this, valorPagamento, forma, tipo, nomeResponsavel(responsavel), observacao);
        pagamentos.add(pagamento);

        StatusPagamento statusAnterior = statusPagamento;
        valorPago = Dinheiro.de(valorPago.add(valorPagamento));
        atualizarStatusPagamento();
        registrar(TipoEvento.PAGAMENTO, "statusPagamento", statusAnterior, statusPagamento,
                tipo + " de R$ " + valorPagamento + " via " + forma + " - saldo R$ " + getSaldo(), responsavel);
        tocar();
        return pagamento;
    }

    public BigDecimal getSaldo() {
        return Dinheiro.de(valorTotal.subtract(valorPago));
    }

    public BigDecimal getLucroEstimado() {
        return Dinheiro.de(valorTotal.subtract(custoTotal));
    }

    public boolean isAtrasado() {
        return !situacao.encerrada() && dataEntrega.isBefore(LocalDate.now());
    }

    public boolean isAtivo() {
        return !situacao.encerrada();
    }

    public List<String> materiaisIndisponiveis() {
        return itens.stream()
                .flatMap(i -> i.getMateriais().stream())
                .filter(m -> !m.disponivel())
                .map(Material::getNome)
                .distinct()
                .toList();
    }

    private void substituirItens(List<ItemPedido> novosItens) {
        if (novosItens == null || novosItens.isEmpty()) {
            throw new IllegalArgumentException("O pedido deve ter pelo menos um item.");
        }
        itens.clear();
        for (ItemPedido item : novosItens) {
            item.vincular(this);
            itens.add(item);
        }
    }

    private void aplicarValores(BigDecimal novoDesconto) {
        BigDecimal bruto = itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal custo = itens.stream().map(ItemPedido::getCustoTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal desc = Dinheiro.de(novoDesconto);
        if (desc.signum() < 0) {
            throw new IllegalArgumentException("Desconto não pode ser negativo.");
        }
        if (desc.compareTo(bruto) > 0) {
            throw new IllegalArgumentException("Desconto não pode ser maior que o valor dos itens.");
        }
        this.valorBruto = Dinheiro.de(bruto);
        this.custoTotal = Dinheiro.de(custo);
        this.desconto = desc;
        this.valorTotal = Dinheiro.de(bruto.subtract(desc));
    }

    private void atualizarStatusPagamento() {
        if (valorPago.signum() == 0) {
            statusPagamento = valorTotal.signum() == 0 ? StatusPagamento.PAGO : StatusPagamento.PENDENTE;
        } else if (valorPago.compareTo(valorTotal) >= 0) {
            statusPagamento = StatusPagamento.PAGO;
        } else {
            statusPagamento = StatusPagamento.PARCIAL;
        }
    }

    private static void validarDataEntrega(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("Informe a data de entrega.");
        }
        if (data.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de entrega não pode estar no passado.");
        }
    }

    private String resumoItens() {
        return itens.stream().map(ItemPedido::resumo).collect(Collectors.joining("; "));
    }

    private void registrarSeMudou(String campo, Object anterior, Object novo, String descricao, String responsavel) {
        if (!Objects.equals(anterior, novo)) {
            registrar(TipoEvento.ALTERACAO, campo, anterior, novo, descricao, responsavel);
        }
    }

    private void registrar(TipoEvento tipo, String campo, Object anterior, Object novo,
                           String descricao, String responsavel) {
        historico.add(new HistoricoPedido(this, tipo, campo, limitar(anterior, 1000), limitar(novo, 1000),
                limitar(descricao, 255), nomeResponsavel(responsavel)));
    }

    private static String limitar(Object valor, int max) {
        if (valor == null) {
            return null;
        }
        String texto = String.valueOf(valor);
        return texto.length() > max ? texto.substring(0, max) : texto;
    }

    private static String nomeResponsavel(String responsavel) {
        return responsavel == null || responsavel.isBlank()
                ? SEM_RESPONSAVEL : Validacao.texto(responsavel, "Responsável", 80);
    }

    private void tocar() {
        atualizadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public CanalOrigem getCanalOrigem() { return canalOrigem; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public String getObservacoes() { return observacoes; }
    public Situacao getSituacao() { return situacao; }
    public StatusPagamento getStatusPagamento() { return statusPagamento; }
    public BigDecimal getValorBruto() { return valorBruto; }
    public BigDecimal getDesconto() { return desconto; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public BigDecimal getValorPago() { return valorPago; }
    public BigDecimal getCustoTotal() { return custoTotal; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public List<ItemPedido> getItens() { return List.copyOf(itens); }
    public List<Pagamento> getPagamentos() { return List.copyOf(pagamentos); }
    public List<HistoricoPedido> getHistorico() { return List.copyOf(historico); }
}
