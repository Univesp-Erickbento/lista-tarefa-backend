package com.familia.listadetarefas.application.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TaskOccurrenceEvent(
        String eventType,
        UUID taskId,
        UUID taskTemplateId,
        UUID familyId,
        UUID assignedToId,
        OffsetDateTime scheduledFor,
        OffsetDateTime occurredAt,
        String recurrenceKey
) {
}
