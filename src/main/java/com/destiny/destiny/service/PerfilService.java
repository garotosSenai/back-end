package com.destiny.destiny.service;

import com.destiny.destiny.entity.Perfil;
import com.destiny.destiny.repository.PerfilRepository;
import com.destiny.destiny.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;

    public PerfilService(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
    }


    public List<Perfil> buscarPerfil (){
        return perfilRepository.findAll();
    }

    public Perfil cadastrarPerfil(Long idUsuario, Perfil perfil) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new RuntimeException("Usuário não existe");
        }
        perfil.setIdPerfil(null);
        perfil.setIdUsuario(idUsuario);
        perfil.setCriadoEm(LocalDateTime.now());
        return perfilRepository.save(perfil);
    }

    public void deletarPerfil (Long idPerfil){
        Perfil perfilExistente = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RuntimeException("Perfil não encontrado"));
        perfilRepository.delete(perfilExistente);
    }

    @Transactional
    public Perfil alterarPerfil(Long idPerfil, Perfil perfil) {
        Perfil p = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RuntimeException("Perfil não encontrado"));

        p.setNome(perfil.getNome());
        p.setGenero(perfil.getGenero());
        p.setIdentidadeGenero(perfil.getIdentidadeGenero());
        p.setMostrarIdentidadeGenero(perfil.isMostrarIdentidadeGenero());
        p.setBio(perfil.getBio());
        p.setLocalizacao(perfil.getLocalizacao());
        p.setFotos(perfil.getFotos());
        p.setAlturaCm(perfil.getAlturaCm());
        p.setSigno(perfil.getSigno());
        p.setEscolaridade(perfil.getEscolaridade());
        p.setEstadoProfissional(perfil.getEstadoProfissional());
        p.setOrientacaoSexual(perfil.getOrientacaoSexual());
        p.setMostrarOrientacao(perfil.isMostrarOrientacao());
        p.setTipoRelacionamento(perfil.getTipoRelacionamento());
        return perfilRepository.save(p);
    }
}