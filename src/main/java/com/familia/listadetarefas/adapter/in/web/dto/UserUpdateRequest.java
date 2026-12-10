package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserUpdateRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @Email(message = "E-mail inválido") String email,
        String senha,
        @NotNull(message = "O grau de parentesco é obrigatório") Short grauParentescoId,
        boolean podeGerenciarTarefas
) {
}