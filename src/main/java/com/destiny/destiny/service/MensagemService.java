package com.destiny.destiny.service;

import com.destiny.destiny.entity.Match;
import com.destiny.destiny.entity.Mensagem;
import com.destiny.destiny.repository.MatchRepository;
import com.destiny.destiny.repository.MensagemRepository;
import com.destiny.destiny.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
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

    public List<Mensagem> buscarMensagem() {
        return mensagemRepository.findAll();
    }

    @Transactional
    public Mensagem cadastrarMensagem(Mensagem mensagem) {
        if (mensagem.getIdMatch() == null || mensagem.getIdRemetente() == null) {
            throw new RuntimeException("Informe idMatch e idRemetente");
        }
        if (mensagem.getConteudo() == null || mensagem.getConteudo().isBlank()) {
            throw new RuntimeException("A mensagem não pode estar vazia");
        }
        if (!usuarioRepository.existsById(mensagem.getIdRemetente())) {
            throw new RuntimeException("O remetente não encontrado");
        }

        Match match = matchRepository.findById(mensagem.getIdMatch())
                .orElseThrow(() -> new RuntimeException("Match não encontrado"));

        boolean fazParteDoMatch = mensagem.getIdRemetente().equals(match.getIdUsuario1())
                || mensagem.getIdRemetente().equals(match.getIdUsuario2());

        if (!fazParteDoMatch) {
            throw new RuntimeException("Remetente não faz parte do match");
        }

        mensagem.setIdMensagem(null);
        mensagem.setEnviadaEm(LocalDateTime.now());
        mensagem.setVisualizadaEm(null);
        return mensagemRepository.save(mensagem);
    }


    @Transactional
    public Mensagem marcarComoVisualizada(Long idMensagem) {
        Mensagem mensagem = mensagemRepository.findById(idMensagem)
                .orElseThrow(() -> new RuntimeException("Mensagem não encontrada"));

        if (mensagem.getVisualizadaEm() == null) {
            mensagem.setVisualizadaEm(LocalDateTime.now());
        }

        return mensagemRepository.save(mensagem);
    }

    @Transactional
    public void deletarMensagem (Long idMensagem) {
        Mensagem mensagemlExistente = mensagemRepository.findById(idMensagem)
                .orElseThrow(() -> new RuntimeException("Mensagem não encontrada"));
        mensagemRepository.delete(mensagemlExistente);
    }
}