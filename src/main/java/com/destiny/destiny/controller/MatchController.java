package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Match;
import com.destiny.destiny.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public List<Match> buscar (){
        return matchService.buscarMatch();
    }

    @PostMapping
    public Match cadastrar (@Valid @RequestBody Match match){
        return matchService.cadastrarMatch(match);
    }

    @DeleteMapping ("/{idMatch}")
    public void deletar (@PathVariable("idMatch") Long idMatch){
        matchService.deletarMatch(idMatch);
    }
}
