package br.com.pedidoemdia.domain;

import java.util.Map;
import java.util.Set;

public enum Situacao {
    RECEBIDO,
    AGUARDANDO_MATERIAL,
    EM_PRODUCAO,
    PRONTO,
    ENTREGUE,
    CANCELADO;

    private static final Map<Situacao, Set<Situacao>> TRANSICOES = Map.of(
            RECEBIDO, Set.of(AGUARDANDO_MATERIAL, EM_PRODUCAO),
            AGUARDANDO_MATERIAL, Set.of(EM_PRODUCAO),
            EM_PRODUCAO, Set.of(AGUARDANDO_MATERIAL, PRONTO),
            PRONTO, Set.of(ENTREGUE),
            ENTREGUE, Set.of(),
            CANCELADO, Set.of());

    public boolean podeIrPara(Situacao nova) {
        return nova != null && TRANSICOES.get(this).contains(nova);
    }

    public boolean permiteEdicao() {
        return this == RECEBIDO || this == AGUARDANDO_MATERIAL;
    }

    public boolean encerrada() {
        return this == ENTREGUE || this == CANCELADO;
    }
}
