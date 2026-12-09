package com.familia.listadetarefas.application.service;

import com.familia.listadetarefas.domain.exception.BadRequestException;
import com.familia.listadetarefas.domain.exception.ResourceNotFoundException;
import com.familia.listadetarefas.domain.model.GrauParentesco;
import com.familia.listadetarefas.domain.model.User;
import com.familia.listadetarefas.domain.port.in.UserUseCase;
import com.familia.listadetarefas.domain.port.out.GrauParentescoRepository;
import com.familia.listadetarefas.domain.port.out.PasswordEncoderPort;
import com.familia.listadetarefas.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        GrauParentesco grau = grauParentescoRepository.findById(grauParentescoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grau de parentesco não encontrado"));

        String emailNormalizado = (email != null && !email.isBlank())
                ? email.trim().toLowerCase()
                : null;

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
}