package com.miriapp.oficial.util;

public enum TipoAnuncioEnum {

    PRODUTO("produto"),
    SERVICO("servico");

    private final String valor;

    TipoAnuncioEnum(String valor) {
        // Correção de 'string' para 'String'
        this.valor = valor;
    }

    public String getValor() {
        // Correção de 'string' para 'String' e camelCase no método
        return valor;
    }
}
