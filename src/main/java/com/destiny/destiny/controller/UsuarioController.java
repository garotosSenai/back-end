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
    public List<Usuario> buscarUsuario(){
        return usuarioService.buscarUsuario();
    }

    @PostMapping
    public void cadastrarUsuario(@RequestBody  @Valid  Usuario usuario){
        usuarioService.cadastrarUsuario(usuario);
    }

    @PutMapping("/{id}")
    public void alterarUsuario(@PathVariable Long id, @RequestBody Usuario usuario){
        usuarioService.alterarUsuario(id, usuario);
    }


    @DeleteMapping ("/{id}")
    public void deletar (@PathVariable Long id){
        usuarioService.deletarUsuario(id);
    }

}
