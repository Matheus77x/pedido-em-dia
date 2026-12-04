package br.com.pedidoemdia;

import br.com.pedidoemdia.domain.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private final Cliente ana = new Cliente("Ana Silva", "83999999999", null);

    private ItemPedido caneca(String arte, int qtd, Material... materiais) {
        return new ItemPedido("Caneca", qtd, arte, new BigDecimal("35.00"), new BigDecimal("12.00"),
                List.of(materiais));
    }

    private Pedido novoPedido(ItemPedido... itens) {
        return new Pedido(ana, CanalOrigem.WHATSAPP, LocalDate.now().plusDays(5), new BigDecimal("10.00"),
                "Casamento", List.of(itens), "Helena");
    }

    @Test
    void calculaValoresDoPedido() {
        Pedido p = novoPedido(caneca("Azul", 2), caneca("Rosa", 1));
        assertEquals(new BigDecimal("105.00"), p.getValorBruto());
        assertEquals(new BigDecimal("95.00"), p.getValorTotal());
        assertEquals(new BigDecimal("36.00"), p.getCustoTotal());
        assertEquals(new BigDecimal("59.00"), p.getLucroEstimado());
        assertEquals(StatusPagamento.PENDENTE, p.getStatusPagamento());
        assertEquals(TipoEvento.CRIACAO, p.getHistorico().get(0).getTipo());
    }

    @Test
    void registraSinalParcialEQuitacao() {
        Pedido p = novoPedido(caneca("Azul", 2)); // total 60
        assertEquals(TipoPagamento.SINAL, p.registrarPagamento(new BigDecimal("20"), FormaPagamento.PIX, "Ana", null).getTipo());
        assertEquals(StatusPagamento.PARCIAL, p.getStatusPagamento());
        assertEquals(TipoPagamento.PARCIAL, p.registrarPagamento(new BigDecimal("10"), FormaPagamento.DINHEIRO, "Ana", null).getTipo());
        assertThrows(RegraNegocioException.class,
                () -> p.registrarPagamento(new BigDecimal("100"), FormaPagamento.PIX, "Ana", null));
        assertEquals(TipoPagamento.QUITACAO, p.registrarPagamento(new BigDecimal("30"), FormaPagamento.PIX, "Ana", null).getTipo());
        assertEquals(StatusPagamento.PAGO, p.getStatusPagamento());
        assertEquals(new BigDecimal("0.00"), p.getSaldo());
    }

    @Test
    void naoEntregaComSaldoEmAberto() {
        Pedido p = novoPedido(caneca("Azul", 1)); // total 25
        p.avancarSituacao(Situacao.EM_PRODUCAO, "Bruno", null);
        p.avancarSituacao(Situacao.PRONTO, "Bruno", null);
        assertThrows(RegraNegocioException.class, () -> p.avancarSituacao(Situacao.ENTREGUE, "Carla", null));
        p.registrarPagamento(new BigDecimal("25"), FormaPagamento.PIX, "Carla", null);
        p.avancarSituacao(Situacao.ENTREGUE, "Carla", null);
        assertEquals(Situacao.ENTREGUE, p.getSituacao());
    }

    @Test
    void edicaoGeraHistoricoESoAntesDaProducao() {
        Pedido p = novoPedido(caneca("Azul", 2));
        p.alterarDetalhes(LocalDate.now().plusDays(6), BigDecimal.ZERO, "Casamento",
                List.of(caneca("Verde", 2)), "Helena");
        assertTrue(p.getHistorico().stream().anyMatch(h -> h.getCampo().equals("itens")
                && h.getValorNovo().contains("Verde") && h.getResponsavel().equals("Helena")));
        assertEquals(new BigDecimal("70.00"), p.getValorTotal());
        p.avancarSituacao(Situacao.EM_PRODUCAO, "Bruno", null);
        assertThrows(RegraNegocioException.class, () -> p.alterarDetalhes(LocalDate.now().plusDays(6),
                BigDecimal.ZERO, null, List.of(caneca("Preta", 2)), "Helena"));
    }

    @Test
    void naoIniciaProducaoSemMaterial() {
        Material fita = new Material("Fita de cetim", "m", BigDecimal.ZERO, BigDecimal.ONE, new BigDecimal("2"));
        Pedido p = novoPedido(caneca("Azul", 1, fita));
        assertThrows(RegraNegocioException.class, () -> p.avancarSituacao(Situacao.EM_PRODUCAO, "Bruno", null));
        p.avancarSituacao(Situacao.AGUARDANDO_MATERIAL, "Bruno", "Comprar fita");
        fita.registrarEntrada(new BigDecimal("10"));
        p.avancarSituacao(Situacao.EM_PRODUCAO, "Bruno", null);
        assertEquals(Situacao.EM_PRODUCAO, p.getSituacao());
    }

    @Test
    void naoPulaEtapasEPermiteCancelar() {
        Pedido p = novoPedido(caneca("Azul", 1));
        assertThrows(RegraNegocioException.class, () -> p.avancarSituacao(Situacao.PRONTO, null, null));
        p.cancelar("Cliente desistiu", "Helena");
        assertEquals(Situacao.CANCELADO, p.getSituacao());
        assertThrows(RegraNegocioException.class,
                () -> p.registrarPagamento(BigDecimal.TEN, FormaPagamento.PIX, null, null));
    }

    @Test
    void validaEntradas() {
        assertThrows(IllegalArgumentException.class, () -> caneca("Azul", 0));
        assertThrows(IllegalArgumentException.class, () -> new Pedido(ana, CanalOrigem.PRESENCIAL,
                LocalDate.now().minusDays(1), null, null, List.of(caneca("Azul", 1)), null));
        assertThrows(IllegalArgumentException.class, () -> new Pedido(ana, CanalOrigem.PRESENCIAL,
                LocalDate.now().plusDays(1), new BigDecimal("999"), null, List.of(caneca("Azul", 1)), null));
    }
}
