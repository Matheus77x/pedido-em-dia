package br.com.pedidoemdia.dto;

import br.com.pedidoemdia.domain.FormaPagamento;

import java.math.BigDecimal;

public record DadosPagamento(BigDecimal valor, FormaPagamento forma, String responsavel, String observacao) {
}
