package com.destiny.destiny.service;

import com.destiny.destiny.entity.PreferenciaBusca;
import com.destiny.destiny.repository.PreferenciaBuscaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

@Service
public class PreferenciaBuscaService {

    private final PreferenciaBuscaRepository preferenciaBuscaRepository;

    public PreferenciaBuscaService(PreferenciaBuscaRepository preferenciaBuscaRepository) {
        this.preferenciaBuscaRepository = preferenciaBuscaRepository;
    }

    public List<PreferenciaBusca> buscarPreferencia() {
        List<PreferenciaBusca> preferenciaList = new ArrayList<>();
        return preferenciaBuscaRepository.findAll();
    }

    public PreferenciaBusca cadastrarPreferencia(PreferenciaBusca p) {
        return preferenciaBuscaRepository.save(p);
    }

    @Transactional
    public void alterarPreferencia(@PathVariable Long id, @RequestBody PreferenciaBusca p) {
        PreferenciaBusca preferenciaBusca = preferenciaBuscaRepository.getReferenceById(id);
        preferenciaBusca.setIdUsuario(p.getIdUsuario());
        preferenciaBusca.setGeneros(p.getGeneros());
        preferenciaBusca.setIdadeMinima(p.getIdadeMinima());
        preferenciaBusca.setIdadeMaxima(p.getIdadeMaxima());
        preferenciaBusca.setDistanciaMaximaKm(p.getDistanciaMaximaKm());
        preferenciaBusca.setAlturaMinimaCm(p.getAlturaMinimaCm());
        preferenciaBusca.setAlturaMaximaCm(p.getAlturaMaximaCm());
        preferenciaBusca.setSigno(p.getSigno());
        preferenciaBusca.setEscolaridade(p.getEscolaridade());
        preferenciaBusca.setEstadoProfissional(p.getEstadoProfissional());
        preferenciaBusca.setTipoRelacionamento(p.getTipoRelacionamento());
        preferenciaBuscaRepository.save(preferenciaBusca);
    }

    public void deletarPrefencia(@PathVariable Long id) {
        preferenciaBuscaRepository.deleteById(id);
    }
}