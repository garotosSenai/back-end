package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Mensagem;
import com.destiny.destiny.service.MensagemService;
import jakarta.validation.Valid;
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
    public List<Mensagem> buscarMensagem() {
        return mensagemService.buscarMensagem();
    }

    @PostMapping
    public Mensagem cadastrarMensagem(@RequestBody @Valid Mensagem mensagem) {
        return mensagemService.cadastrarMensagem(mensagem);
    }

    @PutMapping("/{id}/visualizar")
    public Mensagem marcarComoVisualizada(@PathVariable Long id) {
        return mensagemService.marcarComoVisualizada(id);
    }

    @DeleteMapping("/{id}")
    public void deletarMensagem(@PathVariable Long id) {
        mensagemService.deletarMensagem(id);
    }
}


