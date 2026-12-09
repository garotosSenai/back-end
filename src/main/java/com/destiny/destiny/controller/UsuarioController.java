package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Usuario;
import com.destiny.destiny.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/usuarios")
public class UsuarioController {


    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> buscar (){
        return usuarioService.buscarUsuario();
    }

    @PostMapping
    public void cadastrar (@Valid @RequestBody Usuario usuario){
        usuarioService.cadastrarUsuario(usuario);
    }

    @DeleteMapping ("/{idUsuario}")
    public void deletar (@PathVariable("idUsuario") Long idUsuario){
        usuarioService.deletarUsuario(idUsuario);
    }

    @PutMapping ("/{idUsuario}")
    public void alterar (@Valid @PathVariable("idUsuario") Long id, @RequestBody Usuario u){
        usuarioService.alterarUsuario(id, u);
    }

}
