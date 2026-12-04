package com.familia.listadetarefas.adapter.in.web.controller;

import com.familia.listadetarefas.adapter.in.web.dto.*;
import com.familia.listadetarefas.adapter.in.web.mapper.WebMapper;
import com.familia.listadetarefas.adapter.in.web.security.UserPrincipal;
import com.familia.listadetarefas.domain.model.enums.TaskStatus;
import com.familia.listadetarefas.domain.port.in.TaskUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskUseCase taskUseCase;

    public TaskController(TaskUseCase taskUseCase) {
        this.taskUseCase = taskUseCase;
    }

    /**
     * Filtro de período: use inicio (inclusivo) e fim (exclusivo), ambos em ISO-8601 com
     * offset, ex.: inicio=2026-11-28T03:00:00.000Z&fim=2026-11-29T03:00:00.000Z.
     * Quem chama calcula "hoje" no fuso local e manda o intervalo já convertido.
     *
     * "data" (YYYY-MM-DD) continua aceito por compatibilidade, mas vale o dia inteiro em
     * UTC - o que erra o "hoje" de quem está em outro fuso. Prefira inicio/fim.
     */
    @GetMapping
    public List<TaskResponse> listar(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) UUID assignedTo
    ) {
        if (inicio == null && fim == null && data != null) {
            inicio = data.atStartOfDay().atOffset(ZoneOffset.UTC);
            fim = inicio.plusDays(1);
        }
        return taskUseCase.listar(principal.getDomainUser(), inicio, fim, status, assignedTo).stream()
                .map(WebMapper::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse criar(@AuthenticationPrincipal UserPrincipal principal,
                               @Valid @RequestBody TaskCreateRequest request) {
        var task = taskUseCase.criar(principal.getDomainUser(), request.taskTemplateId(),
                request.horario(), request.assignedToId(), request.pontos());
        return WebMapper.toResponse(task);
    }

    @PutMapping("/{id}")
    public TaskResponse atualizar(@AuthenticationPrincipal UserPrincipal principal,
                                   @PathVariable UUID id, @RequestBody TaskUpdateRequest request) {
        var task = taskUseCase.atualizar(principal.getDomainUser(), id, request.titulo(), request.descricao(),
                request.horario(), request.assignedToId(), request.pontos());
        return WebMapper.toResponse(task);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        taskUseCase.excluir(principal.getDomainUser(), id);
    }

    @PatchMapping("/{id}/concluir")
    public TaskResponse concluir(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return WebMapper.toResponse(taskUseCase.concluir(principal.getDomainUser(), id));
    }

    @PatchMapping("/{id}/avaliar")
    public TaskResponse avaliar(@AuthenticationPrincipal UserPrincipal principal,
                                 @PathVariable UUID id, @Valid @RequestBody TaskEvaluateRequest request) {
        return WebMapper.toResponse(taskUseCase.avaliar(principal.getDomainUser(), id, request.avaliacao()));
    }

    @GetMapping("/{id}/history")
    public List<TaskHistoryResponse> historico(@AuthenticationPrincipal UserPrincipal principal,
                                                @PathVariable UUID id) {
        return taskUseCase.historico(principal.getDomainUser(), id).stream()
                .map(WebMapper::toResponse)
                .toList();
    }
}
