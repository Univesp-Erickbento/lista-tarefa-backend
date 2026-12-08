package com.familia.listadetarefas.adapter.in.web.controller;

import com.familia.listadetarefas.adapter.in.web.dto.FamilyResponse;
import com.familia.listadetarefas.adapter.in.web.dto.LinkFamilyBranchRequest;
import com.familia.listadetarefas.adapter.in.web.dto.LinkFamilyBranchResponse;
import com.familia.listadetarefas.adapter.in.web.security.UserPrincipal;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.port.in.FamilyUseCase;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
public class FamilyLinkController {

    private final FamilyUseCase familyUseCase;

    public FamilyLinkController(FamilyUseCase familyUseCase) {
        this.familyUseCase = familyUseCase;
    }

    @PostMapping({
            "/api/familias/{familiaPaiId}/vincular-ramo",
            "/families/{familiaPaiId}/vincular-ramo"
    })
    public LinkFamilyBranchResponse vincularRamo(
            @PathVariable UUID familiaPaiId,
            @Valid @RequestBody LinkFamilyBranchRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        List<Family> estrutura = familyUseCase.vincularRamoExistente(
                familiaPaiId, request.codigoRamo(), request.rotuloRamo(), principal.getDomainUser());

        FamilyResponse principalResponse = toResponse(estrutura.getFirst());
        List<FamilyResponse> ramos = new ArrayList<>();
        for (int i = 1; i < estrutura.size(); i++) {
            ramos.add(toResponse(estrutura.get(i)));
        }
        return new LinkFamilyBranchResponse(principalResponse, ramos);
    }

    private FamilyResponse toResponse(Family family) {
        return new FamilyResponse(
                family.getId(), family.getNome(), family.getEndereco(), family.getCodigoConvite(),
                family.getTipo(), family.getParentFamilyId(), family.getCreatedAt(), family.getRotuloRamo()
        );
    }
}
