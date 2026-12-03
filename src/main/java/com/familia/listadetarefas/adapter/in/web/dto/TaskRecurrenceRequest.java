package com.familia.listadetarefas.adapter.in.web.dto;

import com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record TaskRecurrenceRequest(
        boolean enabled,
        RecurrenceFrequency frequency,
        List<DayOfWeek> daysOfWeek,
        LocalTime time,
        LocalDate startDate,
        LocalDate endDate,
        List<UUID> assignedToIds
) {
}
