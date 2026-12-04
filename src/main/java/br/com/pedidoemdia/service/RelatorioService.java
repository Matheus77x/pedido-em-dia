package br.com.pedidoemdia.service;

import br.com.pedidoemdia.domain.*;
import br.com.pedidoemdia.dto.Respostas.AgendaDia;
import br.com.pedidoemdia.dto.Respostas.ResumoGeral;
import br.com.pedidoemdia.repository.MaterialRepository;
import br.com.pedidoemdia.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final PedidoRepository pedidos;
    private final MaterialRepository materiais;
    private final PedidoService pedidoService;

    public RelatorioService(PedidoRepository pedidos, MaterialRepository materiais, PedidoService pedidoService) {
        this.pedidos = pedidos;
        this.materiais = materiais;
        this.pedidoService = pedidoService;
    }

    public ResumoGeral resumo() {
        List<Pedido> todos = pedidos.findAll();
        List<Pedido> validos = todos.stream().filter(p -> p.getSituacao() != Situacao.CANCELADO).toList();

        Map<Situacao, Long> porSituacao = new EnumMap<>(Situacao.class);
        for (Situacao s : Situacao.values()) {
            porSituacao.put(s, todos.stream().filter(p -> p.getSituacao() == s).count());
        }
        Map<StatusPagamento, Long> porPagamento = new EnumMap<>(StatusPagamento.class);
        for (StatusPagamento s : StatusPagamento.values()) {
            porPagamento.put(s, validos.stream().filter(p -> p.getStatusPagamento() == s).count());
        }

        BigDecimal faturamento = somar(validos, Pedido::getValorTotal);
        BigDecimal recebido = somar(todos, Pedido::getValorPago);
        BigDecimal aReceber = somar(validos, Pedido::getSaldo);
        BigDecimal custo = somar(validos, Pedido::getCustoTotal);

        return new ResumoGeral(todos.size(), porSituacao, porPagamento,
                todos.stream().filter(Pedido::isAtrasado).count(),
                faturamento, recebido, aReceber, custo, Dinheiro.de(faturamento.subtract(custo)),
                materiais.findAll().stream().filter(Material::abaixoDoMinimo).count());
    }

    public List<AgendaDia> agenda(LocalDate inicio, LocalDate fim) {
        LocalDate de = inicio == null ? LocalDate.now() : inicio;
        LocalDate ate = fim == null ? de.plusDays(13) : fim;
        if (ate.isBefore(de)) {
            throw new IllegalArgumentException("A data final deve ser posterior à inicial.");
        }
        if (de.plusDays(90).isBefore(ate)) {
            throw new IllegalArgumentException("Consulte no máximo 90 dias por vez.");
        }
        List<Pedido> periodo = pedidos.findByDataEntregaBetweenOrderByDataEntregaAsc(de, ate);
        int capacidade = pedidoService.getCapacidadeDiaria();
        List<AgendaDia> dias = new ArrayList<>();
        for (LocalDate d = de; !d.isAfter(ate); d = d.plusDays(1)) {
            LocalDate dia = d;
            long qtd = periodo.stream().filter(p -> p.isAtivo() && p.getDataEntrega().equals(dia)).count();
            dias.add(new AgendaDia(dia, qtd, capacidade, qtd >= capacidade));
        }
        return dias;
    }

    private static BigDecimal somar(List<Pedido> lista, Function<Pedido, BigDecimal> campo) {
        return Dinheiro.de(lista.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
