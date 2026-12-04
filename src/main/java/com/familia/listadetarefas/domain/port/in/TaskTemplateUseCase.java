package com.familia.listadetarefas.domain.port.in;

import com.familia.listadetarefas.domain.model.TaskTemplate;
import com.familia.listadetarefas.domain.model.TaskTemplateUserStats;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.model.TaskRecurrence;

import java.util.List;
import java.util.UUID;

public interface TaskTemplateUseCase {

    List<TaskTemplate> listarCatalogo(User quemEstaAgindo);

    TaskTemplate criar(User quemEstaAgindo, String tituloPadrao, String descricaoPadrao,
                        String categoria, Integer pontosPadrao);

    List<TaskTemplateUserStats> estatisticasPorPessoa(User quemEstaAgindo, UUID taskTemplateId);

    TaskTemplate atualizar(User quemEstaAgindo, UUID id, String tituloPadrao,
                           String descricaoPadrao, Integer pontosPadrao, String motivoAlteracao);

    TaskTemplate configurarRecorrencia(User quemEstaAgindo, UUID id, TaskRecurrence recurrence);
}
