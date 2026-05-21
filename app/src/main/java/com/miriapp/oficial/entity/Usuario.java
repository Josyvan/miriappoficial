package com.miriapp.oficial.entity;

/**
 * Created by josivan-nt on 04/01/2018.
 */

public class Usuario {

    private String idUsuario;
    private String nome;
    private String sorenome;
    private String cpf;
    private String email;
    private String senha;

    public boolean isEmail_existente() {
        return email_existente;
    }

    public void setEmail_existente(boolean email_existente) {
        this.email_existente = email_existente;
    }

    private  boolean email_existente ;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }



    public String getSorenome() {
        return sorenome;
    }

    public void setSorenome(String sorenome) {
        this.sorenome = sorenome;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
