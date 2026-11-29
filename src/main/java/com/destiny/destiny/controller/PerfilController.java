package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Perfil;
import com.destiny.destiny.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("api/perfis")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public List<Perfil> buscar() {
        return perfilService.buscarPerfil();
    }

    @PostMapping
    public void cadastrar(@RequestBody @Valid Perfil perfil) {
        perfilService.cadastrarPerfil(perfil);
    }

    @PutMapping("/{id}")
    public void alterar(@PathVariable Long id, @RequestBody Perfil perfil) {
        perfilService.alterarPerfil(id, perfil);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        perfilService.deletarPerfil(id);
    }
}
