package com.familia.listadetarefas.adapter.in.web.controller;

import com.familia.listadetarefas.adapter.in.web.dto.*;
import com.familia.listadetarefas.adapter.in.web.mapper.WebMapper;
import com.familia.listadetarefas.adapter.in.web.security.UserPrincipal;
import com.familia.listadetarefas.domain.model.TaskRecurrence;
import com.familia.listadetarefas.domain.port.in.TaskTemplateUseCase;
import com.familia.listadetarefas.domain.port.in.TaskUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/task-templates")
public class TaskTemplateController {

    private final TaskTemplateUseCase taskTemplateUseCase;
    private final TaskUseCase taskUseCase;

    public TaskTemplateController(TaskTemplateUseCase taskTemplateUseCase, TaskUseCase taskUseCase) {
        this.taskTemplateUseCase = taskTemplateUseCase;
        this.taskUseCase = taskUseCase;
    }

    @GetMapping
    public List<TaskTemplateResponse> listar(@AuthenticationPrincipal UserPrincipal principal) {
        return taskTemplateUseCase.listarCatalogo(principal.getDomainUser()).stream()
                .map(WebMapper::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskTemplateResponse criar(@AuthenticationPrincipal UserPrincipal principal,
                                       @Valid @RequestBody TaskTemplateCreateRequest request) {
        var template = taskTemplateUseCase.criar(principal.getDomainUser(), request.tituloPadrao(),
                request.descricaoPadrao(), request.categoria(), request.pontosPadrao());
        return WebMapper.toResponse(template);
    }

    @GetMapping("/{id}/stats")
    public List<TemplateUserStatsResponse> estatisticas(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable UUID id) {
        return taskTemplateUseCase.estatisticasPorPessoa(principal.getDomainUser(), id).stream()
                .map(WebMapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}")
    public TaskTemplateResponse atualizar(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable UUID id,
                                          @Valid @RequestBody TaskTemplateUpdateRequest request) {
        var template = taskTemplateUseCase.atualizar(principal.getDomainUser(), id,
                request.tituloPadrao(), request.descricaoPadrao(),
                request.pontosPadrao(), request.motivoAlteracao());
        return WebMapper.toResponse(template);
    }

    @PatchMapping("/{id}/recurrence")
    public TaskTemplateResponse configurarRecorrencia(@AuthenticationPrincipal UserPrincipal principal,
                                                       @PathVariable UUID id,
                                                       @Valid @RequestBody TaskRecurrenceRequest request) {
        TaskRecurrence recurrence = new TaskRecurrence();
        recurrence.setEnabled(request.enabled());
        recurrence.setFrequency(request.frequency());
        recurrence.setDaysOfWeek(request.daysOfWeek());
        recurrence.setTime(request.time());
        recurrence.setStartDate(request.startDate());
        recurrence.setEndDate(request.endDate());
        recurrence.setAssignedToIds(request.assignedToIds());
        return WebMapper.toResponse(taskTemplateUseCase.configurarRecorrencia(
                principal.getDomainUser(), id, recurrence));
    }

    @PostMapping("/{id}/occurrences")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse criarOcorrencia(@AuthenticationPrincipal UserPrincipal principal,
                                         @PathVariable UUID id,
                                         @Valid @RequestBody TaskOccurrenceCreateRequest request) {
        UUID assignedToId = request.assignedToId() != null
                ? request.assignedToId()
                : principal.getDomainUser().getId();
        var task = taskUseCase.criar(principal.getDomainUser(), id, request.horario(),
                assignedToId, request.pontos());
        return WebMapper.toResponse(task);
    }
}
