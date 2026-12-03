package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TaskTemplateUpdateRequest(
        @Size(max = 150) String tituloPadrao,
        String descricaoPadrao,
        @Positive Integer pontosPadrao,
        @Size(max = 255) String motivoAlteracao
) {
}
