package com.destiny.controller;

import com.destiny.entity.Denuncia;
import com.destiny.service.DenunciaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("denuncias")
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
    public Denuncia cadastrar (@RequestBody Denuncia denuncia){
        return denunciaService.cadastrarDenuncia(denuncia);
    }

    @DeleteMapping ("/{idDenuncia}")
    public void deletar (@PathVariable ("idDenuncia") Long idDenuncia){
        denunciaService.deletarDenuncia(idDenuncia);
    }

    @PutMapping ("/{idDenuncia}")
    public Denuncia alterar (@PathVariable ("idDenuncia") Long idDenuncia, @RequestBody Denuncia denuncia){
        return denunciaService.alterarDenuncia(idDenuncia, denuncia);
    }
}
