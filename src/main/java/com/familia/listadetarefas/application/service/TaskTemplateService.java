package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.BusinessException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.TaskTemplate;
import com.familia.listadetarefas.domain.model.TaskTemplateUserStats;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.model.TaskRecurrence;
import com.familia.listadetarefas.domain.port.in.TaskTemplateUseCase;
import com.familia.listadetarefas.domain.port.out.TaskTemplateRepository;
import com.familia.listadetarefas.domain.port.out.TaskTemplateUserStatsRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskTemplateService implements TaskTemplateUseCase {

    private final TaskTemplateRepository taskTemplateRepository;
    private final TaskTemplateUserStatsRepository statsRepository;
    private final JdbcTemplate jdbcTemplate;

    public TaskTemplateService(TaskTemplateRepository taskTemplateRepository,
                                TaskTemplateUserStatsRepository statsRepository,
                                JdbcTemplate jdbcTemplate) {
        this.taskTemplateRepository = taskTemplateRepository;
        this.statsRepository = statsRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskTemplate> listarCatalogo(User quemEstaAgindo) {
        return taskTemplateRepository.findByFamilyIdAndAtivoTrue(quemEstaAgindo.getFamily().getId());
    }

    @Override
    @Transactional
    public TaskTemplate criar(User quemEstaAgindo, String tituloPadrao, String descricaoPadrao,
                               String categoria, Integer pontosPadrao) {
        TaskTemplate template = new TaskTemplate();
        template.setFamily(quemEstaAgindo.getFamily());
        template.setTituloPadrao(tituloPadrao);
        template.setDescricaoPadrao(descricaoPadrao);
        template.setCategoria(categoria);
        template.setPontosPadrao(pontosPadrao);
        template.setAtivo(true);

        try {
            return taskTemplateRepository.save(template);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Já existe uma tarefa com esse nome no catálogo da família");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskTemplateUserStats> estatisticasPorPessoa(UUID taskTemplateId) {
        if (!taskTemplateRepository.existsById(taskTemplateId)) {
            throw new ResourceNotFoundException("Tarefa do catálogo não encontrada");
        }
        return statsRepository.findByTaskTemplateId(taskTemplateId);
    }

    @Override
    @Transactional
    public TaskTemplate atualizar(User quemEstaAgindo, UUID id, String tituloPadrao,
                                  String descricaoPadrao, Integer pontosPadrao,
                                  String motivoAlteracao) {
        TaskTemplate template = taskTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa do catálogo não encontrada"));

        if (!template.getFamily().getId().equals(quemEstaAgindo.getFamily().getId())) {
            throw new ResourceNotFoundException("Tarefa do catálogo não encontrada nesta família");
        }

        jdbcTemplate.queryForObject(
                "select set_config('app.current_user_id', ?, true)",
                String.class,
                quemEstaAgindo.getId().toString());
        jdbcTemplate.queryForObject(
                "select set_config('app.motivo_alteracao', ?, true)",
                String.class,
                motivoAlteracao == null ? "" : motivoAlteracao);

        if (tituloPadrao != null) template.setTituloPadrao(tituloPadrao);
        if (descricaoPadrao != null) template.setDescricaoPadrao(descricaoPadrao);
        if (pontosPadrao != null) template.setPontosPadrao(pontosPadrao);

        try {
            return taskTemplateRepository.save(template);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Não foi possível atualizar os parâmetros da tarefa");
        }
    }

    @Override
    @Transactional
    public TaskTemplate configurarRecorrencia(User quemEstaAgindo, UUID id, TaskRecurrence recurrence) {
        TaskTemplate template = taskTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa do catálogo não encontrada"));

        if (!template.getFamily().getId().equals(quemEstaAgindo.getFamily().getId())) {
            throw new ResourceNotFoundException("Tarefa do catálogo não encontrada nesta família");
        }

        if (recurrence.isEnabled()) {
            if (recurrence.getFrequency() == null) {
                throw new BusinessException("Informe a frequência da recorrência");
            }
            if (recurrence.getStartDate() == null) {
                throw new BusinessException("Informe a data inicial da recorrência");
            }
            if (recurrence.getEndDate() != null && recurrence.getEndDate().isBefore(recurrence.getStartDate())) {
                throw new BusinessException("A data final não pode ser anterior à data inicial");
            }
            if (recurrence.getFrequency() == com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency.WEEKLY
                    && (recurrence.getDaysOfWeek() == null || recurrence.getDaysOfWeek().isEmpty())) {
                throw new BusinessException("Informe ao menos um dia da semana");
            }
        }

        template.setRecurrence(recurrence);
        try {
            return taskTemplateRepository.save(template);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Não foi possível configurar a recorrência");
        }
    }
}
