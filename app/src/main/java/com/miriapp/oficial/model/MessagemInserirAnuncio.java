package com.miriapp.oficial.model;

/**
 * Created by josivan-nt on 05/08/2018.
 */

public class MessagemInserirAnuncio {

    private  String idAnuncio;
    private  boolean isEndereco;
    private  boolean isSaldo;
    private  boolean sucesso;
    private  Integer anuncios_restantes;

    public Integer getAnuncios_restantes() {
        return anuncios_restantes;
    }

    public void setAnuncios_restantes(Integer anuncios_restantes) {
        this.anuncios_restantes = anuncios_restantes;
    }
    public String getIdAnuncio() {
        return idAnuncio;
    }

    public void setIdAnuncio(String idAnuncio) {
        this.idAnuncio = idAnuncio;
    }

    public boolean isEndereco() {
        return isEndereco;
    }

    public void setEndereco(boolean endereco) {
        isEndereco = endereco;
    }

    public boolean isSaldo() {
        return isSaldo;
    }

    public void setSaldo(boolean saldo) {
        isSaldo = saldo;
    }
    public boolean isSucesso() {
        return sucesso;
    }

    public void setSucesso(boolean sucesso) {
        this.sucesso = sucesso;
    }

}
