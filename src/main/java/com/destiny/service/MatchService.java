package com.destiny.service;

import com.destiny.entity.Match;
import com.destiny.entity.Mensagem;
import com.destiny.repository.MatchRepository;
import com.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final UsuarioRepository usuarioRepository;

    public MatchService(MatchRepository matchRepository, UsuarioRepository usuarioRepository) {
        this.matchRepository = matchRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Match> buscarMatch (){
        return matchRepository.findAll();
    }

    public Match cadastrarMatch (Match match){
        if (match.getIdUsuario1() == null || match.getIdUsuario2() == null){
            throw new RuntimeException("Informe o idUsuario1 e idUsuario2");
        }
        if (match.getIdUsuario1().equals(match.getIdUsuario2())){
            throw new RuntimeException("Usuário não pode dar match consigo mesmo");
        }
        if (!usuarioRepository.existsById(match.getIdUsuario1())){
            throw new RuntimeException("Usuário 1 não encontrado");
        }
        if (!usuarioRepository.existsById(match.getIdUsuario2())){
            throw new RuntimeException("Usuário 2 não encontrado");
        }
        if (match.getIdUsuario1() > match.getIdUsuario2()){
            Long idTemporario = match.getIdUsuario1();
            match.setIdUsuario1(match.getIdUsuario2());
            match.setIdUsuario2(idTemporario);
        }
        if (matchRepository.existsByIdUsuario1AndIdUsuario2(match.getIdUsuario1(), match.getIdUsuario2())) {
            throw new RuntimeException("Match já existe");
        }
        match.setIdMatch(null);
        match.setAtivo(true);
        match.setCriadoEm(LocalDateTime.now());
        return matchRepository.save(match);
    }

    public void deletarMatch (Long idMatch){
        Match matchlExistente = matchRepository.findById(idMatch)
                .orElseThrow(() -> new RuntimeException("Match não encontrado"));
        matchRepository.delete(matchlExistente);
    }
}
