package br.com.pedidoemdia.dto;

import java.math.BigDecimal;
import java.util.List;

public record DadosItem(
        String produto,
        Integer quantidade,
        String personalizacao,
        BigDecimal valorUnitario,
        BigDecimal custoUnitario,
        List<Long> materiaisIds) {
}
