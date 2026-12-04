package com.familia.listadetarefas;

import com.familia.listadetarefas.application.service.Autorizacao;
import com.familia.listadetarefas.domain.exception.AcessoNegadoException;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TaskAuthorizationTest {

    @Test
    void membroNaoPodeAdministrar() {
        User membro = user(false, UUID.randomUUID(), UUID.randomUUID());

        AcessoNegadoException ex = assertThrows(AcessoNegadoException.class,
                () -> Autorizacao.exigirAdministrador(membro));

        assertEquals("Apenas administradores da família podem realizar esta ação", ex.getMessage());
    }

    @Test
    void administradorPodeAdministrar() {
        User administrador = user(true, UUID.randomUUID(), UUID.randomUUID());
        assertDoesNotThrow(() -> Autorizacao.exigirAdministrador(administrador));
    }

    @Test
    void recursosDeOutraFamiliaNaoSaoAceitos() {
        UUID familiaAtual = UUID.randomUUID();
        UUID outraFamilia = UUID.randomUUID();

        User ator = user(true, familiaAtual, UUID.randomUUID());
        Family familia = new Family();
        familia.setId(outraFamilia);

        assertFalse(Autorizacao.mesmaFamilia(ator, familia));
    }

    @Test
    void recursosDaMesmaFamiliaSaoAceitos() {
        UUID familiaAtual = UUID.randomUUID();
        User ator = user(true, familiaAtual, UUID.randomUUID());
        Family familia = new Family();
        familia.setId(familiaAtual);

        assertTrue(Autorizacao.mesmaFamilia(ator, familia));
    }

    private User user(boolean administrador, UUID familyId, UUID userId) {
        Family family = new Family();
        family.setId(familyId);

        User user = new User();
        user.setId(userId);
        user.setFamily(family);
        user.setPodeGerenciarTarefas(administrador);
        return user;
    }
}
