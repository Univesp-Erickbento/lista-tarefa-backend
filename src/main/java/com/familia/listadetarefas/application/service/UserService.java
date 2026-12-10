package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.BadRequestException;
import com.familia.listadetarefas.domain.exception.BusinessException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.GrauParentesco;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.port.in.UserUseCase;
import com.familia.listadetarefas.domain.port.out.GrauParentescoRepository;
import com.familia.listadetarefas.domain.port.out.PasswordEncoderPort;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService implements UserUseCase {

    private final UserRepository userRepository;
    private final GrauParentescoRepository grauParentescoRepository;
    private final PasswordEncoderPort passwordEncoder;

    public UserService(UserRepository userRepository, GrauParentescoRepository grauParentescoRepository,
                       PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.grauParentescoRepository = grauParentescoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> listarFamilia(User quemEstaAgindo) {
        return userRepository.findByFamilyId(quemEstaAgindo.getFamily().getId());
    }

    @Override
    @Transactional
    public User adicionarMembro(User quemEstaAgindo, String nome, String email, String senha,
                                Short grauParentescoId, boolean podeGerenciarTarefas) {
        validarAdministrador(quemEstaAgindo);
        GrauParentesco grau = grauParentescoRepository.findById(grauParentescoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grau de parentesco não encontrado"));

        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado != null) {
            if (userRepository.findByEmail(emailNormalizado).isPresent()) {
                throw new BadRequestException("Já existe um usuário cadastrado com este e-mail");
            }
            if (senha == null || senha.isBlank()) {
                throw new BadRequestException("Informe uma senha inicial para que o membro possa fazer login");
            }
        }

        User novo = new User();
        novo.setFamily(quemEstaAgindo.getFamily());
        novo.setNome(nome.trim());
        novo.setEmail(emailNormalizado);
        novo.setGrauParentesco(grau);
        novo.setPodeGerenciarTarefas(podeGerenciarTarefas);

        if (senha != null && !senha.isBlank()) {
            novo.setSenhaHash(passwordEncoder.encode(senha));
        }

        return userRepository.save(novo);
    }

    @Override
    @Transactional
    public User editarMembro(User quemEstaAgindo, UUID membroId, String nome, String email, String senha,
                             Short grauParentescoId, boolean podeGerenciarTarefas) {
        validarAdministrador(quemEstaAgindo);

        User membro = userRepository.findById(membroId)
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado"));

        if (!membro.getFamily().getId().equals(quemEstaAgindo.getFamily().getId())) {
            throw new BadRequestException("Este membro não pertence à sua família");
        }

        if (membro.getId().equals(quemEstaAgindo.getId()) && !podeGerenciarTarefas) {
            throw new BadRequestException("Você não pode remover sua própria permissão de administrador");
        }

        GrauParentesco grau = grauParentescoRepository.findById(grauParentescoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grau de parentesco não encontrado"));

        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado != null) {
            userRepository.findByEmail(emailNormalizado)
                    .filter(existente -> !existente.getId().equals(membro.getId()))
                    .ifPresent(existente -> {
                        throw new BadRequestException("Já existe outro usuário cadastrado com este e-mail");
                    });
        }

        membro.setNome(nome.trim());
        membro.setEmail(emailNormalizado);
        membro.setGrauParentesco(grau);
        membro.setPodeGerenciarTarefas(podeGerenciarTarefas);

        if (senha != null && !senha.isBlank()) {
            membro.setSenhaHash(passwordEncoder.encode(senha));
        }

        return userRepository.save(membro);
    }

    @Override
    @Transactional
    public void excluirMembro(User quemEstaAgindo, UUID membroId) {
        validarAdministrador(quemEstaAgindo);

        if (quemEstaAgindo.getId().equals(membroId)) {
            throw new BadRequestException("Você não pode excluir seu próprio usuário");
        }

        User membro = userRepository.findById(membroId)
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado"));

        if (!membro.getFamily().getId().equals(quemEstaAgindo.getFamily().getId())) {
            throw new BadRequestException("Este membro não pertence à sua família");
        }

        try {
            userRepository.deleteById(membroId);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Não é possível excluir este membro porque ele já possui tarefas ou histórico registrados");
        }
    }

    private void validarAdministrador(User usuario) {
        if (usuario == null || !usuario.isPodeGerenciarTarefas()) {
            throw new BadRequestException("Apenas administradores podem gerenciar membros da família");
        }
    }

    private String normalizarEmail(String email) {
        return (email != null && !email.isBlank()) ? email.trim().toLowerCase() : null;
    }
}