package com.miriapp.oficial.util;

/**
 * Created by josivan-nt on 08/01/2018.
 */

public enum CategoriaEnum {
    SELECIONAR(1,       "📋 Selecione a categoria..."),
    IMOVEIS(2,          "🏠 Imóveis"),
    ELETRONICOS(3,      "📱 Eletrônicos"),
    PARA_SUA_CASA(4,    "🛋️ Para a sua casa"),
    MODA_BELEZA(5,      "👗 Moda e Beleza"),
    VEICULOS(6,         "🚗 Veículos"),
    GENERO_ALIMENTICIO(7, "🍎 Gêneros Alimentícios"),
    ESPORTE_LAZER(8,    "⚽ Esporte e Lazer"),
    AGRO_INDUSTRIA(9,   "🌾 Agro e Indústria"),
    COMERCIO_ESCRITORIO(10, "💼 Comércio e Escritório"),
    ARTIGO_INFANTIL(11, "🧸 Artigo Infantil");

    private int cod;
    private String descricao;

    private CategoriaEnum(int cod, String descricao){
        this.cod = cod;
       this.descricao = descricao;

     }

    public int getCod() {
        return cod;
    }

    public String getDescricao() {
        return descricao;
    }

}
