package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.BadRequestException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.Family;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.port.in.FamilyUseCase;
import com.familia.listadetarefas.domain.port.out.FamilyRepository;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
    private final UserRepository userRepository;

    public FamilyService(FamilyRepository familyRepository) {
        this(familyRepository, null);
    }

    @Autowired
    public FamilyService(FamilyRepository familyRepository, UserRepository userRepository) {
        this.familyRepository = familyRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public List<Family> vincularRamoExistente(UUID familiaPaiId, String codigoRamo,
                                               String rotuloRamo, User usuarioAutenticado) {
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
        familiaRamo.setRotuloRamo(normalizarRotulo(rotuloRamo));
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

    @Override
    @Transactional(readOnly = true)
    public List<Family> listarTodas(User usuarioAutenticado) {
        validarAdministrador(usuarioAutenticado);
        UUID principalId = raiz(usuarioAutenticado.getFamily());
        List<Family> resultado = new ArrayList<>();
        familyRepository.findById(principalId).ifPresent(resultado::add);
        resultado.addAll(familyRepository.findByParentFamilyId(principalId));
        return resultado;
    }

    public List<Family> vincularRamoExistente(UUID familiaPaiId, String codigoRamo,
                                               User usuarioAutenticado) {
        return vincularRamoExistente(familiaPaiId, codigoRamo, null, usuarioAutenticado);
    }

    @Override
    @Transactional(readOnly = true)
    public Family buscarPorCodigo(String codigoRamo, User usuarioAutenticado) {
        validarAdministrador(usuarioAutenticado);
        String codigoNormalizado = codigoRamo == null ? "" : codigoRamo.trim();
        if (codigoNormalizado.isEmpty()) {
            throw new BadRequestException("O código da família é obrigatório");
        }
        return familyRepository.findByCodigoConviteIgnoreCase(codigoNormalizado)
                .or(() -> familyRepository.findAll().stream()
                        .filter(f -> f.getCodigoConvite() != null
                                && f.getCodigoConvite().trim().equalsIgnoreCase(codigoNormalizado))
                        .findFirst())
                .orElseThrow(() -> new ResourceNotFoundException("Família não encontrada pelo código informado"));
    }

    @Override
    @Transactional(readOnly = true)
    public Family buscar(UUID familyId, User usuarioAutenticado) {
        validarAdministrador(usuarioAutenticado);
        Family family = familyRepository.findById(familyId)
                .orElseThrow(() -> new ResourceNotFoundException("Família ou ramo não encontrado"));
        validarPertencimento(family, usuarioAutenticado);
        return family;
    }

    @Override
    @Transactional
    public Family editar(UUID familyId, String nome, String endereco,
                         String rotuloRamo, User usuarioAutenticado) {
        validarAdministrador(usuarioAutenticado);
        Family family = familyRepository.findById(familyId)
                .orElseThrow(() -> new ResourceNotFoundException("Família ou ramo não encontrado"));
        validarPertencimento(family, usuarioAutenticado);

        if (nome != null) {
            String nomeNormalizado = nome.trim();
            if (nomeNormalizado.isEmpty()) {
                throw new BadRequestException("O nome não pode ficar vazio");
            }
            family.setNome(nomeNormalizado);
        }
        if (endereco != null) {
            family.setEndereco(endereco.trim().isEmpty() ? null : endereco.trim());
        }
        if (rotuloRamo != null) {
            family.setRotuloRamo(normalizarRotulo(rotuloRamo));
        }
        return familyRepository.save(family);
    }

    @Override
    @Transactional
    public void excluir(UUID familyId, User usuarioAutenticado) {
        validarAdministrador(usuarioAutenticado);
        Family family = familyRepository.findById(familyId)
                .orElseThrow(() -> new ResourceNotFoundException("Família ou ramo não encontrado"));
        validarPertencimento(family, usuarioAutenticado);

        List<Family> descendentes = familyRepository.findByParentFamilyId(familyId);
        if (!descendentes.isEmpty()) {
            throw new BadRequestException("Não é possível excluir uma família ou ramo que possui ramos vinculados");
        }
        if (userRepository != null && !userRepository.findByFamilyId(familyId).isEmpty()) {
            throw new BadRequestException("Não é possível excluir uma família ou ramo que possui membros cadastrados");
        }
        familyRepository.deleteById(familyId);
    }

    public Family editar(UUID familyId, String nome, String endereco,
                         User usuarioAutenticado) {
        return editar(familyId, nome, endereco, null, usuarioAutenticado);
    }

    private String normalizarRotulo(String rotuloRamo) {
        if (rotuloRamo == null) return null;
        String normalizado = rotuloRamo.trim();
        if (normalizado.isEmpty()) return null;
        if (normalizado.length() > 50) {
            throw new BadRequestException("O rótulo deve ter no máximo 50 caracteres");
        }
        return normalizado;
    }

    private void validarAdministrador(User usuarioAutenticado) {
        if (usuarioAutenticado == null || !usuarioAutenticado.isPodeGerenciarTarefas()) {
            throw new BadRequestException("Apenas administradores podem gerenciar famílias e ramos");
        }
    }

    private void validarPertencimento(Family family, User usuarioAutenticado) {
        UUID principalId = raiz(usuarioAutenticado.getFamily());
        UUID familyPrincipalId = raiz(family);
        if (!principalId.equals(familyPrincipalId)) {
            throw new BadRequestException("A família ou ramo não pertence à sua estrutura administrativa");
        }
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
