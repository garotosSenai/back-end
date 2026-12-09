package com.destiny.service;

import com.destiny.entity.PreferenciaBusca;
import com.destiny.repository.PreferenciaBuscaRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PreferenciaBuscaService {

    private final PreferenciaBuscaRepository preferenciaBuscaRepository;
    private final UsuarioRepository usuarioRepository;

    public PreferenciaBuscaService(PreferenciaBuscaRepository preferenciaBuscaRepository, UsuarioRepository usuarioRepository) {
        this.preferenciaBuscaRepository = preferenciaBuscaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<PreferenciaBusca> buscarPreferencia (){
        return preferenciaBuscaRepository.findAll();
    }

    @Transactional
    public PreferenciaBusca cadastrar (Long idUsuario, PreferenciaBusca preferencia){
        if (!usuarioRepository.existsById(idUsuario)){
            throw new RuntimeException("Usuário não encontrado");
        }
        preferencia.setIdPreferencia(null);
        preferencia.setIdUsuario(idUsuario);
        return preferenciaBuscaRepository.save(preferencia);
    }

    @Transactional
    public void deletar (Long idPreferencia){
        PreferenciaBusca preferenciaExistente = preferenciaBuscaRepository.findById(idPreferencia)
                        .orElseThrow(() -> new RuntimeException("Preferência não encontrada"));
        preferenciaBuscaRepository.delete(preferenciaExistente);
    }

    @Transactional
    public PreferenciaBusca alterar (Long idPreferencia, PreferenciaBusca preferencia){
        PreferenciaBusca p = preferenciaBuscaRepository.findById(idPreferencia).orElseThrow(() -> new RuntimeException("Preferência não encontrada"));

        p.setIdadeMinima(preferencia.getIdadeMinima());
        p.setIdadeMaxima(preferencia.getIdadeMaxima());
        p.setDistanciaMaximaKm(preferencia.getDistanciaMaximaKm());
        p.setAlturaMinimaCm(preferencia.getAlturaMinimaCm());
        p.setAlturaMaximaCm(preferencia.getAlturaMaximaCm());
        p.setSigno(preferencia.getSigno());
        p.setEscolaridade(preferencia.getEscolaridade());
        p.setEstadoProfissional(preferencia.getEstadoProfissional());
        p.setTipoRelacionamento(preferencia.getTipoRelacionamento());

        return preferenciaBuscaRepository.save(p);
    }
}
