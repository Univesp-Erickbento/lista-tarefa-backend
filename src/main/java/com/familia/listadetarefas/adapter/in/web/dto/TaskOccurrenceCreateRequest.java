package com.familia.listadetarefas.adapter.in.web.dto;

import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TaskOccurrenceCreateRequest(
        OffsetDateTime horario,
        UUID assignedToId,
        @Positive Integer pontos
) {
}
