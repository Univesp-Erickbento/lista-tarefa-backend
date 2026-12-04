package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.AcessoNegadoException;
import com.familia.listadetarefas.domain.exception.BusinessException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.Task;
import com.familia.listadetarefas.domain.model.TaskHistory;
import com.familia.listadetarefas.domain.model.TaskTemplate;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.model.enums.AvaliacaoTipo;
import com.familia.listadetarefas.domain.model.enums.TaskStatus;
import com.familia.listadetarefas.domain.port.in.TaskUseCase;
import com.familia.listadetarefas.domain.port.out.TaskHistoryRepository;
import com.familia.listadetarefas.domain.port.out.TaskRepository;
import com.familia.listadetarefas.domain.port.out.TaskTemplateRepository;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import com.familia.listadetarefas.application.event.TaskOccurrenceEvent;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService implements TaskUseCase {

    private final TaskRepository taskRepository;
    private final TaskTemplateRepository taskTemplateRepository;
    private final UserRepository userRepository;
    private final TaskHistoryRepository taskHistoryRepository;
    private final TaskHistoryRecorder taskHistoryRecorder;
    private final ApplicationEventPublisher eventPublisher;

    public TaskService(TaskRepository taskRepository, TaskTemplateRepository taskTemplateRepository,
                        UserRepository userRepository, TaskHistoryRepository taskHistoryRepository,
                        TaskHistoryRecorder taskHistoryRecorder,
                        ApplicationEventPublisher eventPublisher) {        this.taskRepository = taskRepository;
        this.taskTemplateRepository = taskTemplateRepository;
        this.userRepository = userRepository;
        this.taskHistoryRepository = taskHistoryRepository;
        this.taskHistoryRecorder = taskHistoryRecorder;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> listar(User ator, OffsetDateTime inicio, OffsetDateTime fim,
                              TaskStatus status, UUID assignedToId) {
        if (inicio != null && fim != null && !inicio.isBefore(fim)) {
            throw new BusinessException("O início do período deve ser anterior ao fim");
        }
        // A busca já é limitada à família de quem está agindo.
        return taskRepository.search(ator.getFamily().getId(), assignedToId, status, inicio, fim);
    }

    @Override
    @Transactional
    public Task criar(User ator, UUID taskTemplateId, OffsetDateTime horario, UUID assignedToId, Integer pontos) {
        Autorizacao.exigirAdministrador(ator);

        TaskTemplate template = taskTemplateRepository.findById(taskTemplateId)
                .filter(t -> Autorizacao.mesmaFamilia(ator, t.getFamily()))
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa do catálogo não encontrada"));

        User assignedTo = userRepository.findById(assignedToId)
                .filter(u -> Autorizacao.mesmaFamilia(ator, u.getFamily()))
                .orElseThrow(() -> new ResourceNotFoundException("Usuário responsável não encontrado"));

        OffsetDateTime horarioEfetivo = horario != null ? horario : OffsetDateTime.now();
        Task task = Task.novaOcorrencia(template, ator.getFamily(), horarioEfetivo, pontos, assignedTo, ator);

        Task salva = taskRepository.save(task);
        taskHistoryRecorder.registrar(salva, "CRIADA", ator);
        eventPublisher.publishEvent(new TaskOccurrenceEvent(
                "TaskOccurrenceCreated", salva.getId(), template.getId(), ator.getFamily().getId(),
                assignedTo.getId(), salva.getHorario(), OffsetDateTime.now(), null));
        return salva;
    }

    @Override
    @Transactional
    public Task atualizar(User ator, UUID taskId, String titulo, String descricao,
                           OffsetDateTime horario, UUID assignedToId, Integer pontos) {
        Autorizacao.exigirAdministrador(ator);
        Task task = buscarOuFalhar(ator, taskId);

        if (titulo != null) task.setTitulo(titulo);
        if (descricao != null) task.setDescricao(descricao);
        if (horario != null) task.setHorario(horario);
        if (pontos != null) task.setPontos(pontos);
        if (assignedToId != null) {
            User novoResponsavel = userRepository.findById(assignedToId)
                    .filter(u -> Autorizacao.mesmaFamilia(ator, u.getFamily()))
                    .orElseThrow(() -> new ResourceNotFoundException("Usuário responsável não encontrado"));
            task.setAssignedTo(novoResponsavel);
        }

        Task atualizada = taskRepository.save(task);
        taskHistoryRecorder.registrar(atualizada, "ALTERADA", ator);
        return atualizada;
    }

    @Override
    @Transactional
    public void excluir(User ator, UUID taskId) {
        Autorizacao.exigirAdministrador(ator);
        Task task = buscarOuFalhar(ator, taskId);
        taskHistoryRecorder.registrar(task, "EXCLUIDA", ator);
        taskRepository.delete(task);
    }

    @Override
    @Transactional
    public Task concluir(User ator, UUID taskId) {
        Task task = buscarOuFalhar(ator, taskId);

        boolean ehResponsavel = task.getAssignedTo().getId().equals(ator.getId());
        if (!ehResponsavel && !ator.isPodeGerenciarTarefas()) {
            throw new AcessoNegadoException("Só o responsável pela tarefa ou um administrador pode concluí-la");
        }

        task.concluir(); // regra de transição de estado vive no domínio

        Task concluida = taskRepository.save(task);
        taskHistoryRecorder.registrar(concluida, "CONCLUIDA", ator);
        return concluida;
    }

    @Override
    @Transactional
    public Task avaliar(User ator, UUID taskId, AvaliacaoTipo avaliacao) {
        Autorizacao.exigirAdministrador(ator);
        Task task = buscarOuFalhar(ator, taskId);
        task.avaliar(avaliacao, ator); // regra de transição de estado vive no domínio

        // pontos_ganhos e task_template_user_stats são calculados pela
        // trigger trg_tasks_avaliacao no banco, ao gravar esta mudança.
        Task avaliada = taskRepository.save(task);
        taskHistoryRecorder.registrar(avaliada, "AVALIADA", ator);
        return avaliada;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskHistory> historico(User ator, UUID taskId) {
        buscarOuFalhar(ator, taskId); // garante que a tarefa é da família de quem pede
        return taskHistoryRepository.findByTaskId(taskId);
    }

    /** Responde "não encontrada" também quando a tarefa existe em OUTRA família. */
    private Task buscarOuFalhar(User ator, UUID id) {
        return taskRepository.findById(id)
                .filter(t -> Autorizacao.mesmaFamilia(ator, t.getFamily()))
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada"));
    }
}
