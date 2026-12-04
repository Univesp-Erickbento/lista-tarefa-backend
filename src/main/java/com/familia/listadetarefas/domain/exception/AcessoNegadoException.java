package com.familia.listadetarefas.domain.exception;

/**
 * A pessoa está autenticada, mas não tem permissão para esta ação (ex.: membro
 * tentando criar tarefa). Não sabe nada sobre HTTP - quem traduz para 403 é o
 * adaptador web (AcessoNegadoExceptionHandler).
 */
public class AcessoNegadoException extends RuntimeException {
    public AcessoNegadoException(String message) {
        super(message);
    }
}
