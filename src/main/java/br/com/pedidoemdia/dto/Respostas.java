package br.com.pedidoemdia.dto;

import br.com.pedidoemdia.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class Respostas {

    private Respostas() {
    }

    public record ClienteResposta(Long id, String nome, String contato, String email, LocalDateTime cadastradoEm) {
        public static ClienteResposta de(Cliente c) {
            return new ClienteResposta(c.getId(), c.getNome(), c.getContato(), c.getEmail(), c.getCadastradoEm());
        }
    }

    public record MaterialResposta(Long id, String nome, String unidade, BigDecimal quantidadeEstoque,
                                   BigDecimal estoqueMinimo, BigDecimal custoUnitario,
                                   boolean disponivel, boolean abaixoDoMinimo) {
        public static MaterialResposta de(Material m) {
            return new MaterialResposta(m.getId(), m.getNome(), m.getUnidade(), m.getQuantidadeEstoque(),
                    m.getEstoqueMinimo(), m.getCustoUnitario(), m.disponivel(), m.abaixoDoMinimo());
        }
    }

    public record MaterialResumo(Long id, String nome, boolean disponivel) {
    }

    public record ItemResposta(Long id, String produto, Integer quantidade, String personalizacao,
                               BigDecimal valorUnitario, BigDecimal custoUnitario, BigDecimal subtotal,
                               List<MaterialResumo> materiais) {
        public static ItemResposta de(ItemPedido i) {
            return new ItemResposta(i.getId(), i.getProduto(), i.getQuantidade(), i.getPersonalizacao(),
                    i.getValorUnitario(), i.getCustoUnitario(), i.getSubtotal(),
                    i.getMateriais().stream()
                            .map(m -> new MaterialResumo(m.getId(), m.getNome(), m.disponivel()))
                            .toList());
        }
    }

    public record PagamentoResposta(Long id, BigDecimal valor, FormaPagamento forma, TipoPagamento tipo,
                                    LocalDateTime dataPagamento, String recebidoPor, String observacao) {
        public static PagamentoResposta de(Pagamento p) {
            return new PagamentoResposta(p.getId(), p.getValor(), p.getForma(), p.getTipo(),
                    p.getDataPagamento(), p.getRecebidoPor(), p.getObservacao());
        }
    }

    public record HistoricoResposta(Long id, TipoEvento tipo, String campo, String valorAnterior,
                                    String valorNovo, String descricao, String responsavel,
                                    LocalDateTime dataHora) {
        public static HistoricoResposta de(HistoricoPedido h) {
            return new HistoricoResposta(h.getId(), h.getTipo(), h.getCampo(), h.getValorAnterior(),
                    h.getValorNovo(), h.getDescricao(), h.getResponsavel(), h.getDataHora());
        }
    }

    public record PedidoResumo(Long id, String cliente, String contato, String produtos, LocalDate dataEntrega,
                               Situacao situacao, StatusPagamento statusPagamento, BigDecimal valorTotal,
                               BigDecimal valorPago, BigDecimal saldo, boolean atrasado) {
        public static PedidoResumo de(Pedido p) {
            String produtos = String.join(", ", p.getItens().stream()
                    .map(i -> i.getQuantidade() + "x " + i.getProduto()).toList());
            return new PedidoResumo(p.getId(), p.getCliente().getNome(), p.getCliente().getContato(), produtos,
                    p.getDataEntrega(), p.getSituacao(), p.getStatusPagamento(), p.getValorTotal(),
                    p.getValorPago(), p.getSaldo(), p.isAtrasado());
        }
    }

    public record PedidoDetalhe(Long id, ClienteResposta cliente, CanalOrigem canalOrigem, LocalDate dataEntrega,
                                String observacoes, Situacao situacao, StatusPagamento statusPagamento,
                                boolean atrasado, boolean editavel, String motivoCancelamento,
                                BigDecimal valorBruto, BigDecimal desconto, BigDecimal valorTotal,
                                BigDecimal valorPago, BigDecimal saldo, BigDecimal custoTotal,
                                BigDecimal lucroEstimado, List<String> materiaisIndisponiveis,
                                List<ItemResposta> itens, List<PagamentoResposta> pagamentos,
                                List<HistoricoResposta> historico,
                                LocalDateTime criadoEm, LocalDateTime atualizadoEm) {
        public static PedidoDetalhe de(Pedido p) {
            return new PedidoDetalhe(p.getId(), ClienteResposta.de(p.getCliente()), p.getCanalOrigem(),
                    p.getDataEntrega(), p.getObservacoes(), p.getSituacao(), p.getStatusPagamento(),
                    p.isAtrasado(), p.getSituacao().permiteEdicao(), p.getMotivoCancelamento(),
                    p.getValorBruto(), p.getDesconto(), p.getValorTotal(), p.getValorPago(), p.getSaldo(),
                    p.getCustoTotal(), p.getLucroEstimado(), p.materiaisIndisponiveis(),
                    p.getItens().stream().map(ItemResposta::de).toList(),
                    p.getPagamentos().stream().map(PagamentoResposta::de).toList(),
                    p.getHistorico().stream().map(HistoricoResposta::de).toList(),
                    p.getCriadoEm(), p.getAtualizadoEm());
        }
    }

    public record AgendaDia(LocalDate data, long pedidos, int capacidade, boolean lotado) {
    }

    public record ResumoGeral(long totalPedidos, Map<Situacao, Long> porSituacao,
                              Map<StatusPagamento, Long> porStatusPagamento, long atrasados,
                              BigDecimal faturamentoPrevisto, BigDecimal totalRecebido, BigDecimal totalAReceber,
                              BigDecimal custoEstimado, BigDecimal lucroEstimado,
                              long materiaisAbaixoDoMinimo) {
    }
}
