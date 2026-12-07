package com.destiny.destiny.service;

import com.destiny.destiny.entity.Perfil;
import com.destiny.destiny.entity.TratadorErros;
import com.destiny.destiny.repository.PerfilRepository;
import com.destiny.destiny.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;

    public PerfilService(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
    }


    public List<Perfil> buscarPerfil(Long idVisualizador) {
        return perfilRepository.findAll().stream()
                .map(p -> aplicarPrivacidade(p, idVisualizador))
                .toList();
    }


    public Perfil buscarPerfilPorId(Long idPerfil, Long idVisualizador) {
        Perfil p = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new TratadorErros.RecursoNaoEncontradoException("Perfil não encontrado"));
        return aplicarPrivacidade(p, idVisualizador);
    }

    public Perfil cadastrarPerfil(Long idUsuario, Perfil perfil) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new TratadorErros.RecursoNaoEncontradoException("Usuário não existe");
        }
        boolean jaTemPerfil = perfilRepository.findAll().stream()
                .anyMatch(x -> idUsuario.equals(x.getIdUsuario()));
        if (jaTemPerfil) {
            throw new TratadorErros.RegraDeNegocioException("Esse usuário já possui um perfil");
        }
        perfil.setIdPerfil(null);
        perfil.setIdUsuario(idUsuario);
        return perfilRepository.save(perfil);
    }

    @Transactional
    public Perfil alterarPerfil(Long idPerfil, Perfil perfil) {
        Perfil p = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new TratadorErros.RecursoNaoEncontradoException("Perfil não encontrado"));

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

    public void deletarPerfil(Long idPerfil) {
        if (!perfilRepository.existsById(idPerfil)) {
            throw new TratadorErros.RecursoNaoEncontradoException("Perfil não encontrado");
        }
        perfilRepository.deleteById(idPerfil);
    }

    // NOVO: devolve uma CÓPIA, o perfil do banco não é alterado
    private Perfil aplicarPrivacidade(Perfil p, Long idVisualizador) {
        // o dono do perfil vê tudo
        if (idVisualizador != null && idVisualizador.equals(p.getIdUsuario())) {
            return p;
        }

        Perfil c = new Perfil();
        c.setIdPerfil(p.getIdPerfil());
        c.setIdUsuario(p.getIdUsuario());
        c.setNome(p.getNome());
        c.setGenero(p.getGenero());
        c.setBio(p.getBio());
        c.setLocalizacao(p.getLocalizacao());
        c.setFotos(p.getFotos());
        c.setAlturaCm(p.getAlturaCm());
        c.setSigno(p.getSigno());
        c.setEscolaridade(p.getEscolaridade());
        c.setEstadoProfissional(p.getEstadoProfissional());
        c.setTipoRelacionamento(p.getTipoRelacionamento());

        // só mostra se o dono deixou liberado
        c.setMostrarIdentidadeGenero(p.isMostrarIdentidadeGenero());
        c.setIdentidadeGenero(p.isMostrarIdentidadeGenero() ? p.getIdentidadeGenero() : null);
        c.setMostrarOrientacao(p.isMostrarOrientacao());
        c.setOrientacaoSexual(p.isMostrarOrientacao() ? p.getOrientacaoSexual() : null);
        return c;
    }
}
