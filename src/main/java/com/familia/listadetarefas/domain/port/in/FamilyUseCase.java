package com.familia.listadetarefas.domain.port.in;

import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface FamilyUseCase {
    List<Family> vincularRamoExistente(UUID familiaPaiId, String codigoRamo, User usuarioAutenticado);
}
