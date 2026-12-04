package br.com.pedidoemdia.dto;

import br.com.pedidoemdia.domain.CanalOrigem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DadosPedido(
        String cliente,
        String contato,
        String email,
        CanalOrigem canalOrigem,
        LocalDate dataEntrega,
        BigDecimal desconto,
        String observacoes,
        List<DadosItem> itens,
        String responsavel) {
}
