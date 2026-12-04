package br.com.pedidoemdia.dto;

import br.com.pedidoemdia.domain.Situacao;

public record MudancaSituacao(Situacao situacao, String responsavel, String observacao) {
}
