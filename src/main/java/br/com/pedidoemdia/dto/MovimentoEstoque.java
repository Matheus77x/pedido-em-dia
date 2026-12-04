package br.com.pedidoemdia.dto;

import java.math.BigDecimal;

public record MovimentoEstoque(String tipo, BigDecimal quantidade) {
}
