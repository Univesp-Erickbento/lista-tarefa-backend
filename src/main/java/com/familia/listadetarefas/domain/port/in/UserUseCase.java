package com.familia.listadetarefas.domain.port.in;

import com.familia.listadetarefas.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface UserUseCase {

    List<User> listarFamilia(User quemEstaAgindo);

    User adicionarMembro(User quemEstaAgindo, String nome, String email, String senha,
                         Short grauParentescoId, boolean podeGerenciarTarefas);

    User editarMembro(User quemEstaAgindo, UUID membroId, String nome, String email, String senha,
                      Short grauParentescoId, boolean podeGerenciarTarefas);

    void excluirMembro(User quemEstaAgindo, UUID membroId);
}