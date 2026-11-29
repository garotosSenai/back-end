package com.destiny.destiny.service;

import com.destiny.destiny.entity.Match;
import com.destiny.destiny.entity.Mensagem;
import com.destiny.destiny.repository.MatchRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchService {
    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public List<Match> buscarMatch () {
        List<Match> matchList = new ArrayList<>();
        return matchRepository.findAll();
    }

    public Match cadastrarMatch(Match match) {
        return matchRepository.save(match);
    }

    @Transactional
    public void alterarMatch(@PathVariable Long idMatch, @RequestBody Match match) {
        Match m = matchRepository.getReferenceById(idMatch);
        m.setIdUsuario1(match.getIdUsuario1());
        m.setIdUsuario2(match.getIdUsuario2());
        m.setAtivo(match.isAtivo());
        matchRepository.save(m);
    }

    public void deletarMatch(@PathVariable Long idMatch) {
        matchRepository.deleteById(idMatch);
    }
}

