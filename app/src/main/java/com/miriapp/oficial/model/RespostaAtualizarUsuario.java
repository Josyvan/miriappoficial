package com.miriapp.oficial.model;

public class RespostaAtualizarUsuario {

    private boolean email_existente;
    private  boolean um_erro_aconteceu;
    private   boolean sucesso;
    private boolean nome_atualizado;

    public boolean isEmail_atualizado() {
        return email_atualizado;
    }

    public void setEmail_atualizado(boolean email_atualizado) {
        this.email_atualizado = email_atualizado;
    }

    private boolean email_atualizado;


    public boolean isNome_atualizado() {
        return nome_atualizado;
    }

    public void setNome_atualizado(boolean nome_atualizado) {
        this.nome_atualizado = nome_atualizado;
    }


    public boolean isEmail_existente() {
        return email_existente;
    }

    public void setEmail_existente(boolean email_existente) {
        this.email_existente = email_existente;
    }

    public boolean isUm_erro_aconteceu() {
        return um_erro_aconteceu;
    }

    public void setUm_erro_aconteceu(boolean um_erro_aconteceu) {
        this.um_erro_aconteceu = um_erro_aconteceu;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public void setSucesso(boolean sucesso) {
        this.sucesso = sucesso;
    }
}