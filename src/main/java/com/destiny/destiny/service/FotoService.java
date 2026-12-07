package com.destiny.destiny.service;

import com.destiny.destiny.entity.Foto;
import com.destiny.destiny.repository.FotoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FotoService{

private final FotoRepository fotoRepository;

    public FotoService(FotoRepository fotoRepository) {
        this.fotoRepository = fotoRepository;
    }

    public List<Foto> buscarFoto() {
    return fotoRepository.findAll();
}

public Foto cadastrarFoto(Foto foto) {
    if (foto.getUrl() == null || foto.getUrl().isBlank()) {
        throw new RuntimeException("A URL da foto é obrigatória");
    }
    foto.setIdFoto(null);
    foto.setCriadoEm(LocalDateTime.now());
    return fotoRepository.save(foto);
}

public Foto alterarFoto(Long idFoto, Foto foto) {
    Foto f = fotoRepository.findById(idFoto)
            .orElseThrow(() -> new RuntimeException("Foto não encontrada"));
    if (foto.getUrl() == null || foto.getUrl().isBlank()) {
        throw new RuntimeException("A URL da foto é obrigatória");
    }
    f.setUrl(foto.getUrl());
    f.setOrdem(foto.getOrdem());
    return fotoRepository.save(f);
}

public void deletarFoto(Long idFoto) {
    if (!fotoRepository.existsById(idFoto)) {
        throw new RuntimeException("Foto não encontrada");
    }
    fotoRepository.deleteById(idFoto);
    }
}