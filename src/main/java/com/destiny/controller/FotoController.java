package com.destiny.controller;

import com.destiny.entity.Foto;
import com.destiny.service.FotoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("fotos")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @GetMapping
    public List<Foto> buscar (){
        return fotoService.buscarFotos();
    }

    @PostMapping
    public Foto cadastrar (@Valid @RequestBody Foto foto){
        return fotoService.cadastrarFoto(foto);
    }

    @DeleteMapping ("/{idFoto}")
    public void deletar (@PathVariable ("idFoto") Long idFoto){
        fotoService.deletarFoto(idFoto);
    }

    @PutMapping ("/{idFoto}")
    public Foto alterar (@Valid @PathVariable ("idFoto") Long idFoto, @RequestBody Foto foto){
        return fotoService.alterarFoto(idFoto, foto);
    }
}
