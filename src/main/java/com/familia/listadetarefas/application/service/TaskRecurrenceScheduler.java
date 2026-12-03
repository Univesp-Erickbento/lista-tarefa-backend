package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.model.Task;
import com.familia.listadetarefas.domain.model.TaskRecurrence;
import com.familia.listadetarefas.domain.model.TaskTemplate;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency;
import com.familia.listadetarefas.domain.port.out.TaskRepository;
import com.familia.listadetarefas.domain.port.out.TaskTemplateRepository;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.familia.listadetarefas.application.event.TaskOccurrenceEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class TaskRecurrenceScheduler {

    private final TaskTemplateRepository taskTemplateRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TaskRecurrenceScheduler(TaskTemplateRepository taskTemplateRepository,
                                   TaskRepository taskRepository,
                                   UserRepository userRepository) {
        this.taskTemplateRepository = taskTemplateRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.eventPublisher = null;
    }

    @Autowired
    public TaskRecurrenceScheduler(TaskTemplateRepository taskTemplateRepository,
                                   TaskRepository taskRepository,
                                   UserRepository userRepository,
                                   ApplicationEventPublisher eventPublisher) {
        this.taskTemplateRepository = taskTemplateRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(cron = "${app.recurrence-cron:0 5 * * * *}")
    @Transactional
    public void gerarOcorrenciasDoDia() {
        LocalDate hoje = LocalDate.now();

        for (TaskTemplate template : taskTemplateRepository.findRecurringEnabled()) {
            TaskRecurrence recurrence = template.getRecurrence();
            if (recurrence == null || !deveGerarHoje(recurrence, hoje)) continue;

            for (UUID assignedToId : recurrence.getAssignedToIds()) {
                userRepository.findById(assignedToId).ifPresent(assignedTo -> {
                    String recurrenceKey = template.getId() + "|" + hoje + "|" + assignedToId;
                    if (taskRepository.existsByRecurrenceKey(recurrenceKey)) return;

                    LocalTime time = recurrence.getTime() != null ? recurrence.getTime() : LocalTime.of(9, 0);
                    OffsetDateTime horario = hoje.atTime(time).atOffset(ZoneOffset.UTC);
                    Task task = Task.novaOcorrencia(template, template.getFamily(), horario,
                            template.getPontosPadrao(), assignedTo, assignedTo);
                    task.setRecurrenceKey(recurrenceKey);

                    try {
                        Task saved = taskRepository.save(task);
                        if (eventPublisher != null) {
                            eventPublisher.publishEvent(new TaskOccurrenceEvent(
                                    "TaskOccurrenceGenerated", saved.getId(), template.getId(), template.getFamily().getId(),
                                    assignedTo.getId(), saved.getHorario(), OffsetDateTime.now(), recurrenceKey));
                        }
                    } catch (DataIntegrityViolationException ignored) {
                        // Chave única garante idempotência em execução concorrente.
                    }
                });
            }
        }
    }

    public boolean deveGerarHoje(TaskRecurrence recurrence, LocalDate today) {
        if (recurrence.getStartDate() != null && today.isBefore(recurrence.getStartDate())) return false;
        if (recurrence.getEndDate() != null && today.isAfter(recurrence.getEndDate())) return false;

        RecurrenceFrequency frequency = recurrence.getFrequency();
        if (frequency == RecurrenceFrequency.DAILY) return true;
        if (frequency == RecurrenceFrequency.WEEKLY) {
            return recurrence.getDaysOfWeek() != null
                    && recurrence.getDaysOfWeek().contains(today.getDayOfWeek());
        }
        if (frequency == RecurrenceFrequency.MONTHLY) {
            return recurrence.getStartDate() != null
                    && today.getDayOfMonth() == recurrence.getStartDate().getDayOfMonth();
        }
        if (frequency == RecurrenceFrequency.YEARLY) {
            return recurrence.getStartDate() != null
                    && today.getMonth() == recurrence.getStartDate().getMonth()
                    && today.getDayOfMonth() == recurrence.getStartDate().getDayOfMonth();
        }
        return false;
    }
}
