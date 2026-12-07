package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Interacao;
import com.destiny.destiny.service.InteracaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/interacoes")
public class InteracaoController {
    private final InteracaoService interacaoService;

    public InteracaoController(InteracaoService interacaoService) {
        this.interacaoService = interacaoService;
    }

    @GetMapping
    public List<Interacao> buscar (){
        return interacaoService.buscarInteracao();
    }

    @PostMapping
    public Interacao cadastrar (@Valid @RequestBody Interacao interacao){
        return interacaoService.cadastrarInteracao(interacao);
    }

    @DeleteMapping ("/{idInteracao}")
    public void deletar (@PathVariable("idInteracao")Long idInteracao){
        interacaoService.deletarInteracao(idInteracao);
    }

}
