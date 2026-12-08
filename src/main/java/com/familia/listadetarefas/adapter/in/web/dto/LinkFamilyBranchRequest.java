package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LinkFamilyBranchRequest(
        @NotBlank(message = "O código do ramo é obrigatório")
        String codigoRamo,
        @Size(max = 80, message = "O rótulo deve ter no máximo 80 caracteres")
        String rotuloRamo
) {}
