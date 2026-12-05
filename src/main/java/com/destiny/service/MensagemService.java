package com.destiny.service;

import com.destiny.entity.Mensagem;
import com.destiny.repository.MatchRepository;
import com.destiny.repository.MensagemRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatchRepository matchRepository;

    public MensagemService(MensagemRepository mensagemRepository, UsuarioRepository usuarioRepository, MatchRepository matchRepository) {
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.matchRepository = matchRepository;
    }

    public List<Mensagem> buscarMensagem (){
        return mensagemRepository.findAll();
    }

    public Mensagem cadastrarMensagem (Mensagem mensagem){
        if (!usuarioRepository.existsById(mensagem.getIdRemetente())){
            throw new RuntimeException("O remetente não encontrado");
        }
    }

}
