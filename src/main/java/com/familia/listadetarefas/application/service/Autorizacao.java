package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.AcessoNegadoException;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;

/**
 * Regras de autorização da aplicação. Ficam aqui (e não só na camada web) porque
 * são regras de negócio: valem para qualquer porta de entrada, não só para HTTP.
 */
public final class Autorizacao {

    private Autorizacao() {
    }

    public static void exigirAdministrador(User ator) {
        if (ator == null || !ator.isPodeGerenciarTarefas()) {
            throw new AcessoNegadoException("Apenas administradores da família podem realizar esta ação");
        }
    }

    /**
     * Isolamento entre famílias: um recurso só pode ser usado por quem é da família dele.
     * Quem chama costuma responder 404 (e não 403) quando isto dá false, para não revelar
     * que o id existe em outra família.
     */
    public static boolean mesmaFamilia(User ator, Family familia) {
        return ator != null
                && ator.getFamily() != null
                && familia != null
                && ator.getFamily().getId().equals(familia.getId());
    }
}
