package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Foto;
import com.destiny.destiny.service.FotoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/fotos")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @GetMapping
    public List<Foto> buscarFoto() {
        return fotoService.buscarFoto();
    }

    @PostMapping
    public Foto cadastrarFoto(@RequestBody Foto foto) {
        return fotoService.cadastrarFoto(foto);
    }

    @PutMapping("/{id}")
    public Foto alterarFoto(@PathVariable Long id, @RequestBody Foto foto) {
        return fotoService.alterarFoto(id, foto);
    }

    @DeleteMapping("/{id}")
    public void deletarFoto(@PathVariable Long id) {
        fotoService.deletarFoto(id);
    }
}

