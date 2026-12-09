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
    public Perfil cadastrar(@Valid @RequestBody Perfil perfil) {
        return perfilService.cadastrarPerfil(perfil.getIdUsuario(), perfil);
    }

    @DeleteMapping("/{idPerfil}")
    public void deletar(@PathVariable("idPerfil") Long idPerfil) {
        perfilService.deletarPerfil(idPerfil);
    }

    @PutMapping("/{idPerfil}")
    public Perfil alterar(@Valid @PathVariable("idPerfil") Long idPerfil, @RequestBody Perfil perfil) {
        return perfilService.alterarPerfil(idPerfil, perfil);
    }

}