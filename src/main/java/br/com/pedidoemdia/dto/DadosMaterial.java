package br.com.pedidoemdia.dto;

import java.math.BigDecimal;

public record DadosMaterial(String nome, String unidade, BigDecimal quantidadeEstoque,
                            BigDecimal estoqueMinimo, BigDecimal custoUnitario) {
}
