package com.miriapp.oficial.util;

/**
 * Created by josivan-nt on 05/08/2018.
 */

public class MessagemSignUp {

  private boolean sucesso;
  private boolean cpfValido;
    private boolean manutencao;

    public boolean isManutencao() {
        return manutencao;
    }

    public void setManutencao(boolean manutencao) {
        this.manutencao = manutencao;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public void setSucesso(boolean sucesso) {
        this.sucesso = sucesso;
    }

    public boolean isCpfValido() {
        return cpfValido;
    }

    public void setCpfValido(boolean cpfValido) {
        this.cpfValido = cpfValido;
    }
}
