package br.com.pedidoemdia.domain;

final class Validacao {
    private Validacao() {
    }

    static String texto(String valor, String campo, int max) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > max) {
            throw new IllegalArgumentException(campo + " deve ter até " + max + " caracteres.");
        }
        return limpo;
    }

    static String opcional(String valor, String campo, int max) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return texto(valor, campo, max);
    }
}
