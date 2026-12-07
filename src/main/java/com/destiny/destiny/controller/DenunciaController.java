package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Denuncia;
import com.destiny.destiny.service.DenunciaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/denuncias")
public class DenunciaController {
    private final DenunciaService denunciaService;

    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }

    @GetMapping
    public List<Denuncia> buscar (){
        return denunciaService.buscarDenuncia();
    }

    @PostMapping
    public Denuncia cadastrar (@Valid @RequestBody Denuncia denuncia){
        return denunciaService.cadastrarDenuncia(denuncia);
    }


    @PutMapping ("/{idDenuncia}")
    public Denuncia alterar (@Valid @PathVariable ("idDenuncia") Long idDenuncia, @RequestBody Denuncia denuncia){
        return denunciaService.alterarDenuncia(idDenuncia, denuncia);
    }

    @DeleteMapping ("/{idDenuncia}")
    public void deletar (@PathVariable ("idDenuncia") Long idDenuncia){
        denunciaService.deletarDenuncia(idDenuncia);
    }

}
