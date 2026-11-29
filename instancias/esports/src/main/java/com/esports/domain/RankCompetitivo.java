package com.esports.domain;

public enum RankCompetitivo {
    FERRO(1),
    BRONZE(2),
    PRATA(3),
    OURO(4),
    PLATINA(5),
    DIAMANTE(6),
    MESTRE(7),
    DESAFIANTE(8);

    private final int nivel;

    RankCompetitivo(int nivel) {
        this.nivel = nivel;
    }

    public int getNivel() {
        return nivel;
    }
}
