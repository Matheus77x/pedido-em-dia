package br.com.pedidoemdia.domain;
import java.time.LocalDate;
public record DadosPedido(String cliente, String contato, String produto, Integer quantidade,
                          String personalizacao, LocalDate dataEntrega) {
    public void validar() {
        for (String valor : new String[]{cliente, contato, produto, personalizacao}) {
            if (valor == null || valor.isBlank() || valor.length() > 255)
                throw new IllegalArgumentException("Preencha todos os campos de texto (até 255 caracteres).");
        }
        if (quantidade == null || quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if (dataEntrega == null) throw new IllegalArgumentException("Informe a data de entrega.");
    }
}
