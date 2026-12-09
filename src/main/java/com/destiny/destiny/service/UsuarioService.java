package com.destiny.destiny.service;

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

    @Transactional
    public Usuario cadastrarUsuario(Usuario usuario) {
        usuario.setIdUsuario(null);
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setAtivo(true);
        usuario.setCriadoEm(LocalDateTime.now());
        return usuarioRepository.save(usuario);
    }



    @Transactional
    public Usuario alterarUsuario(Long id, Usuario usuario) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        u.setEmail(usuario.getEmail());
        u.setSenha(passwordEncoder.encode(usuario.getSenha()));
        u.setDataNascimento(usuario.getDataNascimento());
        return usuarioRepository.save(u);
    }

    @Transactional
    public void deletarUsuario(Long idUsuario) {
        Usuario usuarioExistente = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuarioRepository.delete(usuarioExistente);
    }

}