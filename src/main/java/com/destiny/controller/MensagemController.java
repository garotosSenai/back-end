package com.destiny.controller;

import com.destiny.entity.Mensagem;
import com.destiny.service.MensagemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("mensagens")
public class MensagemController {

    private final MensagemService mensagemService;

    public MensagemController(MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @GetMapping
    public List<Mensagem> buscar (){
        return mensagemService.buscarMensagem();
    }

    @PostMapping
    public Mensagem cadastrar (@Valid @RequestBody Mensagem mensagem){
        return mensagemService.cadastrarMensagem(mensagem);
    }

    @DeleteMapping ("/{idMensagem}")
    public void deletar (@PathVariable ("idMensagem") Long idMensagem){
        mensagemService.deletarMensagem(idMensagem);
    }

    @PutMapping ("/{idMensagem}/visualizar")
    public Mensagem visualizar (@PathVariable ("idMensagem") Long idMensagem){
        return mensagemService.visualizarMensagem(idMensagem);
    }
}
