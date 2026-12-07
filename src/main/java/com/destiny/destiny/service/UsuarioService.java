package com.destiny.destiny.service;

import com.destiny.destiny.entity.TratadorErros;
import com.destiny.destiny.entity.Usuario;
import com.destiny.destiny.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> buscarUsuario() {
        return usuarioRepository.findAll();
    }

    public Usuario cadastrarUsuario(Usuario u) {
        validarIdade(u.getDataNascimento());
        boolean emailExiste = usuarioRepository.findAll().stream()
                .anyMatch(x -> u.getEmail().equalsIgnoreCase(x.getEmail()));
        if (emailExiste) {
            throw new TratadorErros.RegraDeNegocioException("Já existe um usuário com esse e-mail");
        }
        u.setIdUsuario(null);
        u.setSenha(passwordEncoder.encode(u.getSenha()));
        u.setCriadoEm(LocalDateTime.now());
        u.setAtivo(true);
        return usuarioRepository.save(u);
    }

    @Transactional
    public Usuario alterarUsuario(Long id, Usuario u) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new TratadorErros.RecursoNaoEncontradoException("Usuário não encontrado"));

        if (u.getEmail() != null && !u.getEmail().equalsIgnoreCase(usuario.getEmail())) {
            boolean emailExiste = usuarioRepository.findAll().stream()
                    .anyMatch(x -> u.getEmail().equalsIgnoreCase(x.getEmail())
                            && !x.getIdUsuario().equals(id));
            if (emailExiste) {
                throw new TratadorErros.RegraDeNegocioException("Já existe um usuário com esse e-mail");
            }
            usuario.setEmail(u.getEmail());
        }
        if (u.getSenha() != null && !u.getSenha().isBlank()) {
            if (u.getSenha().length() < 6) {
                throw new TratadorErros.RegraDeNegocioException("A senha deve ter no mínimo 6 caracteres");
            }
            usuario.setSenha(passwordEncoder.encode(u.getSenha()));
        }
        if (u.getDataNascimento() != null) {
            validarIdade(u.getDataNascimento());
            usuario.setDataNascimento(u.getDataNascimento());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void deletarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new TratadorErros.RecursoNaoEncontradoException("Usuário não encontrado"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    private void validarIdade(LocalDate nascimento) {
        if (Period.between(nascimento, LocalDate.now()).getYears() < 18) {
            throw new TratadorErros.RegraDeNegocioException("É necessário ter 18 anos ou mais");
        }
    }
}
