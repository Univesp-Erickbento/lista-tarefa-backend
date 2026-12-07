package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record LinkFamilyBranchRequest(
        @NotBlank(message = "O código do ramo é obrigatório")
        String codigoRamo
) {}
