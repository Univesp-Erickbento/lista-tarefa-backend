package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.BadRequestException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.port.in.FamilyUseCase;
import com.familia.listadetarefas.domain.port.out.FamilyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FamilyService implements FamilyUseCase {

    private final FamilyRepository familyRepository;

    public FamilyService(FamilyRepository familyRepository) {
        this.familyRepository = familyRepository;
    }

    @Override
    @Transactional
    public List<Family> vincularRamoExistente(UUID familiaPaiId, String codigoRamo, User usuarioAutenticado) {
        Family familiaPaiInformada = familyRepository.findById(familiaPaiId)
                .orElseThrow(() -> new ResourceNotFoundException("Família principal não encontrada"));

        if (usuarioAutenticado == null || !usuarioAutenticado.isPodeGerenciarTarefas()) {
            throw new BadRequestException("Apenas administradores podem vincular ramos à família");
        }

        UUID familiaPaiPrincipalId = raiz(familiaPaiInformada);
        UUID familiaUsuarioPrincipalId = usuarioAutenticado.getFamily() == null
                ? null
                : raiz(usuarioAutenticado.getFamily());

        if (!familiaPaiPrincipalId.equals(familiaUsuarioPrincipalId)) {
            throw new BadRequestException("O usuário autenticado não administra esta família");
        }

        String codigoNormalizado = codigoRamo == null ? "" : codigoRamo.trim();
        if (codigoNormalizado.isEmpty()) {
            throw new BadRequestException("O código do ramo é obrigatório");
        }

        Family familiaRamo = familyRepository.findByCodigoConviteIgnoreCase(codigoNormalizado)
                .or(() -> familyRepository.findAll().stream()
                        .filter(f -> f.getCodigoConvite() != null
                                && f.getCodigoConvite().trim().equalsIgnoreCase(codigoNormalizado))
                        .findFirst())
                .orElseThrow(() -> new ResourceNotFoundException("Família de ramo não encontrada pelo código informado"));

        if (familiaPaiPrincipalId.equals(familiaRamo.getId())) {
            throw new BadRequestException("Uma família não pode ser vinculada a si mesma");
        }

        if (familiaRamo.getParentFamilyId() != null) {
            throw new BadRequestException("Este ramo já está vinculado à família principal de código "
                    + (familiaRamo.getParentFamilyId())
                    + ". Um ramo não pode ser vinculado a outra família principal.");
        }

        if (formaCiclo(familiaPaiPrincipalId, familiaRamo.getId())) {
            throw new BadRequestException("Não é possível vincular: isso criaria um ciclo na hierarquia da família");
        }

        familiaRamo.setParentFamilyId(familiaPaiPrincipalId);
        Family ramoAtualizado = familyRepository.save(familiaRamo);

        Family familiaPrincipal = familyRepository.findById(familiaPaiPrincipalId)
                .orElse(familiaPaiInformada);

        List<Family> estrutura = new ArrayList<>();
        estrutura.add(familiaPrincipal);
        List<Family> ramos = familyRepository.findByParentFamilyId(familiaPaiPrincipalId);
        boolean ramoJaListado = ramos.stream()
                .anyMatch(ramo -> ramo.getId().equals(ramoAtualizado.getId()));
        if (!ramoJaListado) {
            ramos = new ArrayList<>(ramos);
            ramos.add(ramoAtualizado);
        }
        estrutura.addAll(ramos);
        return estrutura;
    }

    private UUID raiz(Family family) {
        UUID atual = family.getId();
        Set<UUID> visitados = new HashSet<>();
        while (family != null && family.getParentFamilyId() != null && visitados.add(atual)) {
            atual = family.getParentFamilyId();
            family = familyRepository.findById(atual).orElse(null);
        }
        return atual;
    }

    private boolean formaCiclo(UUID familiaPaiId, UUID familiaRamoId) {
        Set<UUID> visitados = new HashSet<>();
        return verificaDescendente(familiaPaiId, familiaRamoId, visitados);
    }

    private boolean verificaDescendente(UUID atualId, UUID familiaRamoId, Set<UUID> visitados) {
        if (atualId == null || !visitados.add(atualId)) {
            return false;
        }
        if (atualId.equals(familiaRamoId)) {
            return true;
        }
        return familyRepository.findByParentFamilyId(atualId).stream()
                .map(Family::getId)
                .anyMatch(descendenteId -> verificaDescendente(descendenteId, familiaRamoId, visitados));
    }
}
