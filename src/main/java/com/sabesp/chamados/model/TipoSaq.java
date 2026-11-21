package com.sabesp.chamados.model;

public enum TipoSaq {
    PROBLEMAS_PLATAFORMA("Problemas com a Plataforma"),
    RECLAMACAO("Reclamação"),
    SUGESTAO("Sugestão"),
    DUVIDA_SOLICITACAO("Dúvida sobre solicitação"),
    DIFICULDADE_SOLICITACAO("Dificuldade com solicitação"),
    PROBLEMAS_RECORRER("Problemas ao recorrer"),
    OUTROS("Outros");

    private final String rotulo;

    TipoSaq(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
