package br.com.pedidoemdia.service;

import br.com.pedidoemdia.domain.*;
import br.com.pedidoemdia.dto.*;
import br.com.pedidoemdia.dto.Respostas.*;
import br.com.pedidoemdia.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@Transactional
public class PedidoService {

    private static final List<Situacao> ENCERRADAS = List.of(Situacao.ENTREGUE, Situacao.CANCELADO);

    private final PedidoRepository repository;
    private final ClienteService clienteService;
    private final MaterialService materialService;
    private final int capacidadeDiaria;

    public PedidoService(PedidoRepository repository, ClienteService clienteService,
                         MaterialService materialService,
                         @Value("${pedidoemdia.capacidade-diaria:5}") int capacidadeDiaria) {
        this.repository = repository;
        this.clienteService = clienteService;
        this.materialService = materialService;
        this.capacidadeDiaria = capacidadeDiaria;
    }

    public PedidoDetalhe cadastrar(DadosPedido dados) {
        verificarCapacidade(dados.dataEntrega());
        Cliente cliente = clienteService.localizarOuCriar(dados.cliente(), dados.contato(), dados.email());
        Pedido pedido = new Pedido(cliente, dados.canalOrigem(), dados.dataEntrega(), dados.desconto(),
                dados.observacoes(), montarItens(dados.itens()), dados.responsavel());
        return PedidoDetalhe.de(repository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResumo> listar(Situacao situacao, StatusPagamento statusPagamento, LocalDate dataEntrega,
                                     String cliente, Boolean atrasados) {
        String busca = cliente == null ? "" : cliente.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(p -> situacao == null || p.getSituacao() == situacao)
                .filter(p -> statusPagamento == null || p.getStatusPagamento() == statusPagamento)
                .filter(p -> dataEntrega == null || dataEntrega.equals(p.getDataEntrega()))
                .filter(p -> busca.isEmpty() || p.getCliente().getNome().toLowerCase(Locale.ROOT).contains(busca))
                .filter(p -> atrasados == null || !atrasados || p.isAtrasado())
                .sorted(Comparator.comparing(Pedido::getDataEntrega).thenComparing(Pedido::getId))
                .map(PedidoResumo::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoDetalhe detalhar(Long id) {
        return PedidoDetalhe.de(buscar(id));
    }

    public PedidoDetalhe editar(Long id, DadosPedido dados) {
        Pedido pedido = buscar(id);
        if (!Objects.equals(pedido.getDataEntrega(), dados.dataEntrega())) {
            verificarCapacidade(dados.dataEntrega());
        }
        pedido.alterarDetalhes(dados.dataEntrega(), dados.desconto(), dados.observacoes(),
                montarItens(dados.itens()), dados.responsavel());
        return gravar(pedido);
    }

    public PedidoDetalhe mudarSituacao(Long id, MudancaSituacao dados) {
        if (dados == null || dados.situacao() == null) {
            throw new IllegalArgumentException("Informe a nova situação do pedido.");
        }
        Pedido pedido = buscar(id);
        if (dados.situacao() == Situacao.CANCELADO) {
            throw new IllegalArgumentException("Para cancelar use POST /pedidos/{id}/cancelamento informando o motivo.");
        }
        pedido.avancarSituacao(dados.situacao(), dados.responsavel(), dados.observacao());
        return gravar(pedido);
    }

    public PedidoDetalhe cancelar(Long id, DadosCancelamento dados) {
        Pedido pedido = buscar(id);
        pedido.cancelar(dados == null ? null : dados.motivo(), dados == null ? null : dados.responsavel());
        return gravar(pedido);
    }

    public PagamentoResposta registrarPagamento(Long id, DadosPagamento dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Informe os dados do pagamento.");
        }
        Pedido pedido = buscar(id);
        Pagamento pagamento = pedido.registrarPagamento(dados.valor(), dados.forma(), dados.responsavel(),
                dados.observacao());
        repository.flush();
        return PagamentoResposta.de(pagamento);
    }

    @Transactional(readOnly = true)
    public List<PagamentoResposta> pagamentos(Long id) {
        return buscar(id).getPagamentos().stream().map(PagamentoResposta::de).toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoResposta> historico(Long id, TipoEvento tipo) {
        return buscar(id).getHistorico().stream()
                .filter(h -> tipo == null || h.getTipo() == tipo)
                .sorted(Comparator.comparing(HistoricoPedido::getDataHora)
                        .thenComparing(HistoricoPedido::getId).reversed())
                .map(HistoricoResposta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResumo> pedidosDoCliente(Long clienteId) {
        clienteService.consultar(clienteId);
        return repository.findByClienteIdOrderByDataEntregaDesc(clienteId).stream()
                .map(PedidoResumo::de).toList();
    }

    private PedidoDetalhe gravar(Pedido pedido) {
        repository.flush();
        return PedidoDetalhe.de(pedido);
    }

    private Pedido buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado."));
    }

    private List<ItemPedido> montarItens(List<DadosItem> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido deve ter pelo menos um item.");
        }
        return itens.stream()
                .map(i -> new ItemPedido(i.produto(), i.quantidade(), i.personalizacao(), i.valorUnitario(),
                        i.custoUnitario(), materialService.buscarTodos(i.materiaisIds())))
                .toList();
    }

    private void verificarCapacidade(LocalDate data) {
        if (data == null) {
            return;
        }
        long ocupados = repository.countByDataEntregaAndSituacaoNotIn(data, ENCERRADAS);
        if (ocupados >= capacidadeDiaria) {
            throw new RegraNegocioException("A data " + data + " já tem " + ocupados
                    + " pedido(s) e atingiu a capacidade diária (" + capacidadeDiaria + "). Escolha outra data.");
        }
    }

    public int getCapacidadeDiaria() {
        return capacidadeDiaria;
    }
}
