package com.destiny.service;

import com.destiny.entity.Foto;
import com.destiny.entity.Hobby;
import com.destiny.entity.Usuario;
import com.destiny.repository.FotoRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FotoService {

    private final FotoRepository fotoRepository;
    private final UsuarioRepository usuarioRepository;

    public FotoService(FotoRepository fotoRepository, UsuarioRepository usuarioRepository) {
        this.fotoRepository = fotoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Foto> buscarFotos (){
        return fotoRepository.findAll();
    }

    @Transactional
    public Foto cadastrarFoto (Foto foto){
        if (!usuarioRepository.existsById(foto.getIdUsuario())){
            throw new RuntimeException("Usuário não existe");
        }
        foto.setIdFoto(null);
        foto.setCriadoEm(LocalDateTime.now());
        return fotoRepository.save(foto);
    }

    @Transactional
    public void deletarFoto (Long idFoto){
        Foto fotoExistente = fotoRepository.findById(idFoto)
                .orElseThrow(() -> new RuntimeException("Foto não encontrada"));
        fotoRepository.deleteById(idFoto);
    }

    @Transactional
    public Foto alterarFoto (Long idFoto, Foto foto){
        Foto fotoExistente = fotoRepository.findById(idFoto)
                .orElseThrow(() -> new RuntimeException("Foto não encontrada"));
        fotoExistente.setUrl(foto.getUrl());
        return fotoRepository.save(fotoExistente);
    }
}
