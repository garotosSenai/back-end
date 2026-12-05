package com.destiny.service;

import com.destiny.entity.Usuario;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> buscarUsuario() {
        return usuarioRepository.findAll();
    }

    public Usuario cadastrarUsuario(Usuario usuario) {
        usuario.setIdUsuario(null);
        usuario.setAtivo(true);
        usuario.setCriadoEm(LocalDateTime.now());
        return usuarioRepository.save(usuario);
    }

    public void deletarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Usuario alterarUsuario(Long id, Usuario usuario) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        u.setEmail(usuario.getEmail());
        u.setSenha(usuario.getSenha());
        u.setDataNascimento(usuario.getDataNascimento());
        return usuarioRepository.save(u);
    }
}