package com.familia.listadetarefas.application.service;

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
    public List<User> listarFamilia(User ator) {
        return userRepository.findByFamilyId(ator.getFamily().getId());
    }

    @Override
    @Transactional
    public User adicionarMembro(User ator, String nome, String email, String senha,
                                 Short grauParentescoId, boolean podeGerenciarTarefas) {
        Autorizacao.exigirAdministrador(ator);

        GrauParentesco grau = grauParentescoRepository.findById(grauParentescoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grau de parentesco não encontrado"));

        User novo = new User();
        novo.setFamily(ator.getFamily());
        novo.setNome(nome);
        novo.setEmail(email);
        novo.setGrauParentesco(grau);
        novo.setPodeGerenciarTarefas(podeGerenciarTarefas);

        if (senha != null && !senha.isBlank()) {
            novo.setSenhaHash(passwordEncoder.encode(senha));
        }

        return userRepository.save(novo);
    }
}
