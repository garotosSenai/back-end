package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Mensagem;
import com.destiny.destiny.service.MensagemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("api/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;

    public MensagemController(MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @GetMapping
    public List<Mensagem> buscarMensagem(){
        return mensagemService.buscarMensagem();
    }

    @PostMapping
    public void cadastrar (@RequestBody Mensagem mensagem){
        mensagemService.cadastrarMensagem(mensagem);
    }

    @PutMapping ("/{id}")
    public void alterarMensagem(@PathVariable Long id, @RequestBody Mensagem mensagem){
        mensagemService.alterarMensagem(id, mensagem);
    }

}
