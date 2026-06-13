package com.miriapp.oficial.util;

public enum CategoriaServicoEnum {
    SELECIONA( "📋 Selecione a categoria..."),
    BELEZA("💇 Beleza e Estética"),
    REFORMAS("🔨 Reformas e Construção"),
    AULAS("📚 Aulas e Cursos"),
    TECNOLOGIA("💻 Tecnologia e Informática"),
    TRANSPORTE("🚗 Transporte e Entregas"),
    SAUDE("🏥 Saúde e Bem-estar"),
    LIMPEZA("🧹 Limpeza e Conservação"),
    ALIMENTACAO("🍽️ Alimentação e Buffet"),
    EVENTOS("🎉 Eventos e Festas"),
    OUTROS("📦 Outros");

    private final String descricao;

    CategoriaServicoEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
