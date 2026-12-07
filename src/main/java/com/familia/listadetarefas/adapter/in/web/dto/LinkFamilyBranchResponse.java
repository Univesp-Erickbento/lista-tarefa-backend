package com.familia.listadetarefas.adapter.in.web.dto;

import java.util.List;

public record LinkFamilyBranchResponse(
        FamilyResponse familiaPrincipal,
        List<FamilyResponse> ramos
) {}
