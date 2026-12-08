package com.familia.listadetarefas.adapter.in.web.controller;

import com.familia.listadetarefas.adapter.in.web.dto.FamilyResponse;
import com.familia.listadetarefas.adapter.in.web.dto.FamilyUpdateRequest;
import com.familia.listadetarefas.adapter.in.web.security.UserPrincipal;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.port.in.FamilyUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class FamilyManagementController {

    private final FamilyUseCase familyUseCase;

    public FamilyManagementController(FamilyUseCase familyUseCase) {
        this.familyUseCase = familyUseCase;
    }

    @GetMapping({"/families/all", "/api/familias/all", "/api/familias"})
    public List<FamilyResponse> listarTodas(@AuthenticationPrincipal UserPrincipal principal) {
        return familyUseCase.listarTodas(principal.getDomainUser()).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping({"/families/by-code", "/api/familias/by-code", "/api/familias/buscar-codigo"})
    public FamilyResponse buscarPorCodigo(@RequestParam("codigo") String codigo,
                                          @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(familyUseCase.buscarPorCodigo(codigo, principal.getDomainUser()));
    }

    @GetMapping({"/families/{familyId}", "/api/familias/{familyId}"})
    public FamilyResponse buscar(@PathVariable UUID familyId,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(familyUseCase.buscar(familyId, principal.getDomainUser()));
    }

    @PatchMapping({"/families/{familyId}", "/api/familias/{familyId}"})
    public FamilyResponse editar(@PathVariable UUID familyId,
                                 @Valid @RequestBody FamilyUpdateRequest request,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        Family atualizada = familyUseCase.editar(
                familyId, request.nome(), request.endereco(), request.rotuloRamo(), principal.getDomainUser());
        return toResponse(atualizada);
    }

    @DeleteMapping({"/families/{familyId}", "/api/familias/{familyId}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID familyId,
                        @AuthenticationPrincipal UserPrincipal principal) {
        familyUseCase.excluir(familyId, principal.getDomainUser());
    }

    private FamilyResponse toResponse(Family family) {
        return new FamilyResponse(
                family.getId(), family.getNome(), family.getEndereco(), family.getCodigoConvite(),
                family.getTipo(), family.getParentFamilyId(), family.getCreatedAt(), family.getRotuloRamo()
        );
    }
}
