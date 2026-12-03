
package br.com.pedidoemdia.domain;

import java.time.LocalDate;

public record DadosPedido(
        String cliente,
        String contato,
        String produto,
        Integer quantidade,
        String personalizacao,
        LocalDate dataEntrega) {

    public void validar() {
        validarCampo(cliente, "Nome do cliente");
        validarCampo(contato, "Contato");
        validarCampo(produto, "Produto");
        validarCampo(personalizacao, "Personalização");

        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser maior que zero.");
        }

        if (dataEntrega == null) {
            throw new IllegalArgumentException(
                    "Informe a data de entrega.");
        }
    }

    private void validarCampo(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " é obrigatório.");
        }

        if (valor.length() > 255) {
            throw new IllegalArgumentException(
                    campo + " deve ter até 255 caracteres.");
        }
    }
}
