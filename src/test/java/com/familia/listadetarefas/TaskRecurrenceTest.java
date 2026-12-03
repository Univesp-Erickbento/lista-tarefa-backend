package com.familia.listadetarefas;

import com.familia.listadetarefas.application.service.TaskRecurrenceScheduler;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.Task;
import com.familia.listadetarefas.domain.model.TaskRecurrence;
import com.familia.listadetarefas.domain.model.TaskTemplate;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency;
import com.familia.listadetarefas.domain.port.out.TaskRepository;
import com.familia.listadetarefas.domain.port.out.TaskTemplateRepository;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskRecurrenceTest {

    @Test
    void templatePodeGerarOcorrenciasParaUsuariosDiferentes() {
        TaskTemplate template = new TaskTemplate();
        template.setId(UUID.randomUUID());
        template.setTituloPadrao("Lavar louça");
        template.setDescricaoPadrao("Lavar toda a louça");
        template.setPontosPadrao(10);

        Family family = new Family();
        family.setId(UUID.randomUUID());

        User maria = new User();
        maria.setId(UUID.randomUUID());
        User joao = new User();
        joao.setId(UUID.randomUUID());

        Task primeira = Task.novaOcorrencia(template, family, OffsetDateTime.now(), null, maria, maria);
        Task segunda = Task.novaOcorrencia(template, family, OffsetDateTime.now().plusDays(1), null, joao, joao);

        assertSame(template, primeira.getTaskTemplate());
        assertSame(template, segunda.getTaskTemplate());
        assertNotEquals(primeira.getAssignedTo().getId(), segunda.getAssignedTo().getId());
        assertEquals(10, primeira.getPontos());
        assertEquals(10, segunda.getPontos());
    }

    @Test
    void schedulerRejeitaDuplicacaoQuandoChaveJaExiste() {
        TaskTemplateRepository templates = mock(TaskTemplateRepository.class);
        TaskRepository tasks = mock(TaskRepository.class);
        UserRepository users = mock(UserRepository.class);

        UUID templateId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Family family = new Family();
        family.setId(UUID.randomUUID());

        TaskTemplate template = new TaskTemplate();
        template.setId(templateId);
        template.setFamily(family);
        template.setPontosPadrao(5);

        TaskRecurrence recurrence = new TaskRecurrence();
        recurrence.setEnabled(true);
        recurrence.setFrequency(RecurrenceFrequency.DAILY);
        recurrence.setStartDate(LocalDate.now());
        recurrence.setTime(LocalTime.of(9, 0));
        recurrence.setAssignedToIds(List.of(userId));
        template.setRecurrence(recurrence);

        User user = new User();
        user.setId(userId);

        when(templates.findRecurringEnabled()).thenReturn(List.of(template));
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(tasks.existsByRecurrenceKey(templateId + "|" + LocalDate.now() + "|" + userId)).thenReturn(true);

        TaskRecurrenceScheduler scheduler = new TaskRecurrenceScheduler(templates, tasks, users);
        scheduler.gerarOcorrenciasDoDia();

        verify(tasks, never()).save(any(Task.class));
    }

    @Test
    void identificaFrequenciasDiariaSemanalMensalAnual() {
        TaskTemplateRepository templates = mock(TaskTemplateRepository.class);
        TaskRepository tasks = mock(TaskRepository.class);
        UserRepository users = mock(UserRepository.class);
        TaskRecurrenceScheduler scheduler = new TaskRecurrenceScheduler(templates, tasks, users);

        LocalDate today = LocalDate.of(2026, 12, 5);

        TaskRecurrence daily = recurrence(RecurrenceFrequency.DAILY, today);
        assertTrue(scheduler.deveGerarHoje(daily, today));

        TaskRecurrence weekly = recurrence(RecurrenceFrequency.WEEKLY, today);
        weekly.setDaysOfWeek(List.of(today.getDayOfWeek()));
        assertTrue(scheduler.deveGerarHoje(weekly, today));

        TaskRecurrence monthly = recurrence(RecurrenceFrequency.MONTHLY, today);
        assertTrue(scheduler.deveGerarHoje(monthly, today));

        TaskRecurrence yearly = recurrence(RecurrenceFrequency.YEARLY, today);
        assertTrue(scheduler.deveGerarHoje(yearly, today));
    }

    private TaskRecurrence recurrence(RecurrenceFrequency frequency, LocalDate startDate) {
        TaskRecurrence recurrence = new TaskRecurrence();
        recurrence.setEnabled(true);
        recurrence.setFrequency(frequency);
        recurrence.setStartDate(startDate);
        return recurrence;
    }
}
