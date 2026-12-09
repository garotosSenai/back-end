package com.destiny.destiny.service;

import com.destiny.destiny.entity.Foto;
import com.destiny.destiny.repository.FotoRepository;
import com.destiny.destiny.repository.PerfilRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FotoService{


   private final FotoRepository fotoRepository;
    private final PerfilRepository perfilRepository;

    public FotoService(FotoRepository fotoRepository, PerfilRepository perfilRepository) {
        this.fotoRepository = fotoRepository;
        this.perfilRepository = perfilRepository;
    }

    public List<Foto> buscarFoto (){
        return fotoRepository.findAll();
    }

    @Transactional
    public Foto cadastrarFoto (Foto foto){
        if (!perfilRepository.existsById(foto.getIdPerfil())){
            throw new RuntimeException("Perfil não existe");
        }
        foto.setIdFoto(null);
        foto.setCriadoEm(LocalDateTime.now());
        return fotoRepository.save(foto);
    }

    @Transactional
    public void deletarFoto (Long idFoto){
        Foto fotoExistente = fotoRepository.findById(idFoto)
                .orElseThrow(() -> new RuntimeException("Foto não encontrada"));
        fotoRepository.delete(fotoExistente);
    }

    @Transactional
    public Foto alterarFoto (Long idFoto, Foto foto){
        Foto fotoExistente = fotoRepository.findById(idFoto)
                .orElseThrow(() -> new RuntimeException("Foto não encontrada"));
        fotoExistente.setUrl(foto.getUrl());
        return fotoRepository.save(fotoExistente);
    }
}