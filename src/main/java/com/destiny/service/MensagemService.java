package com.destiny.service;

import com.destiny.entity.Match;
import com.destiny.entity.Mensagem;
import com.destiny.entity.Perfil;
import com.destiny.repository.MatchRepository;
import com.destiny.repository.MensagemRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

    @Transactional
    public Mensagem cadastrarMensagem (Mensagem mensagem){
        if (mensagem.getIdMatch() == null || mensagem.getIdRemetente() == null) {
            throw new RuntimeException("Informe idMatch e idRemetente");
        }
        if (mensagem.getConteudo() == null || mensagem.getConteudo().isBlank()) {
            throw new RuntimeException("A mensagem não pode estar vazia");
        }
        if (!usuarioRepository.existsById(mensagem.getIdRemetente())){
            throw new RuntimeException("O remetente não encontrado");
        }
        Match match = matchRepository.findById(mensagem.getIdMatch())
                .orElseThrow(() -> new RuntimeException("Match não encontrado"));
        boolean remetenteMatch = (mensagem.getIdRemetente().equals(match.getIdUsuario1())
                || mensagem.getIdRemetente().equals(match.getIdUsuario2()));
        if (!remetenteMatch) {
            throw new RuntimeException("O remetente não faz parte do match");
        }
        mensagem.setIdMensagem(null);
        mensagem.setEnviadaEm(LocalDateTime.now());
        mensagem.setVisualizadaEm(null);
        return mensagemRepository.save(mensagem);
    }

    @Transactional
    public Mensagem visualizarMensagem (Long idMensagem){
        Mensagem mensagemExistente = mensagemRepository.findById(idMensagem)
                . orElseThrow(() -> new RuntimeException("Mensagem não encontrada"));

        if (mensagemExistente.getVisualizadaEm() == null){
            mensagemExistente.setVisualizadaEm(LocalDateTime.now());
        }
        return mensagemRepository.save(mensagemExistente);
    }

    @Transactional
    public void deletarMensagem (Long idMensagem){
        Mensagem mensagemlExistente = mensagemRepository.findById(idMensagem)
                .orElseThrow(() -> new RuntimeException("Mensagem não encontrada"));
        mensagemRepository.delete(mensagemlExistente);
    }
}
