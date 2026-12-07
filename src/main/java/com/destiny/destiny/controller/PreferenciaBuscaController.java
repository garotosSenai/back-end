package com.destiny.destiny.controller;

import com.destiny.destiny.entity.PreferenciaBusca;
import com.destiny.destiny.service.PreferenciaBuscaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/preferencias")
public class PreferenciaBuscaController {
    private final PreferenciaBuscaService preferenciaBuscaService;

    public PreferenciaBuscaController(PreferenciaBuscaService preferenciaBuscaService) {
        this.preferenciaBuscaService = preferenciaBuscaService;
    }

    @GetMapping
    public List<PreferenciaBusca> buscarPreferencia() {
        return preferenciaBuscaService.buscarPreferencia();
    }

    @PostMapping("/usuario/{idUsuario}")
    public PreferenciaBusca cadastrar(@PathVariable Long idUsuario, @RequestBody @Valid PreferenciaBusca p) {
        return preferenciaBuscaService.cadastrar(idUsuario, p);
    }

    @PutMapping("/{id}")
    public PreferenciaBusca alterar(@PathVariable Long id, @RequestBody PreferenciaBusca p) {
        return preferenciaBuscaService.alterar(id, p);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        preferenciaBuscaService.deletar(id);
    }

}