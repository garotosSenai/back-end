package com.destiny.destiny.service;

import com.destiny.destiny.entity.PreferenciaBusca;
import com.destiny.destiny.entity.TratadorErros;
import com.destiny.destiny.repository.PreferenciaBuscaRepository;
import com.destiny.destiny.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class PreferenciaBuscaService {

    private final PreferenciaBuscaRepository preferenciaBuscaRepository;
    private final UsuarioRepository usuarioRepository;

    public PreferenciaBuscaService(PreferenciaBuscaRepository preferenciaBuscaRepository, UsuarioRepository usuarioRepository) {
        this.preferenciaBuscaRepository = preferenciaBuscaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<PreferenciaBusca> buscarPreferencia() {
        return preferenciaBuscaRepository.findAll();
    }

    public PreferenciaBusca cadastrar(Long idUsuario, PreferenciaBusca preferencia) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new RuntimeException("Usuário não encontrado");
        }
        validarFaixas(preferencia);
        preferencia.setIdPreferencia(null);
        preferencia.setIdUsuario(idUsuario);
        return preferenciaBuscaRepository.save(preferencia);
    }


    public PreferenciaBusca alterar(Long idPreferencia, PreferenciaBusca preferencia) {
        PreferenciaBusca p = preferenciaBuscaRepository.findById(idPreferencia).orElseThrow(() -> new RuntimeException("Preferência não encontrada"));

        validarFaixas(preferencia);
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

    public void deletar(Long idPreferencia) {
        preferenciaBuscaRepository.deleteById(idPreferencia);
    }


    private void validarFaixas(PreferenciaBusca p) {
        Integer idadeMin = p.getIdadeMinima();
        Integer idadeMax = p.getIdadeMaxima();
        Integer alturaMin = p.getAlturaMinimaCm();
        Integer alturaMax = p.getAlturaMaximaCm();
        Double distancia = p.getDistanciaMaximaKm();

        if (idadeMin != null && idadeMin < 18) {
            throw new TratadorErros.RegraDeNegocioException("A idade mínima deve ser pelo menos 18 anos");
        }
        if (idadeMax != null && idadeMax > 99) {
            throw new TratadorErros.RegraDeNegocioException("A idade máxima não pode ultrapassar 99 anos");
        }
        if (idadeMin != null && idadeMax != null && idadeMin > idadeMax) {
            throw new TratadorErros.RegraDeNegocioException("A idade mínima não pode ser maior que a máxima");
        }

        if (alturaMin != null && alturaMin <= 0) {
            throw new TratadorErros.RegraDeNegocioException("A altura mínima deve ser maior que zero");
        }
        if (alturaMax != null && alturaMax <= 0) {
            throw new TratadorErros.RegraDeNegocioException("A altura máxima deve ser maior que zero");
        }
        if (alturaMin != null && alturaMax != null && alturaMin > alturaMax) {
            throw new TratadorErros.RegraDeNegocioException("A altura mínima não pode ser maior que a máxima");
        }

        if (distancia != null && distancia <= 0) {
            throw new TratadorErros.RegraDeNegocioException("A distância máxima deve ser maior que zero");
        }
    }

}