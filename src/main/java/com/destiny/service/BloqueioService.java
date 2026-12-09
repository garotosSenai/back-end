package com.destiny.service;

import com.destiny.entity.Bloqueio;
import com.destiny.entity.Mensagem;
import com.destiny.repository.BloqueioRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BloqueioService {

    private final BloqueioRepository bloqueioRepository;
    private final UsuarioRepository usuarioRepository;

    public BloqueioService(BloqueioRepository bloqueioRepository, UsuarioRepository usuarioRepository) {
        this.bloqueioRepository = bloqueioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Bloqueio> buscarBloqueio (){
        return bloqueioRepository.findAll();
    }

    public Bloqueio cadastrarBloqueio (Bloqueio bloqueio){
            if (bloqueio.getIdBloqueador() == null || bloqueio.getIdBloqueado() == null) {
                throw new RuntimeException("Informe idBloqueador e idBloqueado");
            }
            if (!usuarioRepository.existsById(bloqueio.getIdBloqueador())) {
                throw new RuntimeException("Usuário bloqueador não encontrado");
            }
            if (!usuarioRepository.existsById(bloqueio.getIdBloqueado())) {
                throw new RuntimeException("Usuário bloqueado não encontrado");
            }
            if (bloqueioRepository.existsByIdBloqueadorAndIdBloqueado(bloqueio.getIdBloqueador(), bloqueio.getIdBloqueado())) {
            throw new RuntimeException("Bloqueio já existe");
            }
            bloqueio.setIdBloqueio(null);
            bloqueio.setCriadoEm(LocalDateTime.now());
        return bloqueioRepository.save(bloqueio);
    }

    public void deletarBloqueio (Long idBloqueio){
        Bloqueio bloqueioExistente = bloqueioRepository.findById(idBloqueio)
                .orElseThrow(() -> new RuntimeException("Bloqueio não encontrado"));
        bloqueioRepository.delete(bloqueioExistente);
    }
}
