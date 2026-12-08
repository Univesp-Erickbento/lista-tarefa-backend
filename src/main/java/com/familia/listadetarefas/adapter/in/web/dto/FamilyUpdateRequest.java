package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.Size;

public record FamilyUpdateRequest(
        @Size(min = 1, max = 120, message = "O nome deve ter entre 1 e 120 caracteres")
        String nome,
        @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
        String endereco,
        @Size(max = 50, message = "O rótulo deve ter no máximo 50 caracteres")
        String rotuloRamo
) {}
