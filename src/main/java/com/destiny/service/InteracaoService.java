package com.destiny.service;

import com.destiny.entity.Interacao;
import com.destiny.entity.Mensagem;
import com.destiny.repository.InteracaoRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InteracaoService {

    private final InteracaoRepository interacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public InteracaoService(InteracaoRepository interacaoRepository, UsuarioRepository usuarioRepository) {
        this.interacaoRepository = interacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Interacao> buscarInteracao (){
        return interacaoRepository.findAll();
    }

    public Interacao cadastrarInteracao (Interacao interacao){
        if (interacao.getIdOrigem() == null || interacao.getIdDestino() == null) {
            throw new RuntimeException("Informe idOrigem e idDestino");
        }
        if (!usuarioRepository.existsById(interacao.getIdOrigem())){
            throw new RuntimeException("Usuário de origem não existe");
        }
        if (!usuarioRepository.existsById(interacao.getIdDestino())){
            throw new RuntimeException("Usuário de destino não existe");
        }
        if (interacao.getIdOrigem().equals(interacao.getIdDestino())){
            throw new RuntimeException("O Usuário não pode interagir consigo mesmo");
        }
        if (interacaoRepository.existsByIdOrigemAndIdDestino(interacao.getIdOrigem(), interacao.getIdDestino())) {
            throw new RuntimeException("Interação já registrada");
        }
        interacao.setIdInteracao(null);
        interacao.setCriadoEm(LocalDateTime.now());
        return interacaoRepository.save(interacao);
    }

    public void deletarInteracao (Long idInteracao){
        Interacao interacaoExistente = interacaoRepository.findById(idInteracao)
                .orElseThrow(() -> new RuntimeException("Interacao não encontrada"));
        interacaoRepository.delete(interacaoExistente);
    }
}
