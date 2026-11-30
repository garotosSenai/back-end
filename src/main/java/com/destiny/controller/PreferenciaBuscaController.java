package com.destiny.controller;

import com.destiny.entity.PreferenciaBusca;
import com.destiny.service.PreferenciaBuscaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("preferencias")
public class PreferenciaBuscaController {

    private final PreferenciaBuscaService preferenciaBuscaService;

    public PreferenciaBuscaController(PreferenciaBuscaService preferenciaBuscaService) {
        this.preferenciaBuscaService = preferenciaBuscaService;
    }

    @GetMapping
    public List<PreferenciaBusca> buscar (){
        return preferenciaBuscaService.buscarPreferencia();
    }

    @PostMapping
    public PreferenciaBusca cadastrar (@RequestBody PreferenciaBusca preferenciaBusca){
        return  preferenciaBuscaService.cadastrar(preferenciaBusca.getIdUsuario(), preferenciaBusca);
    }

    @DeleteMapping ("/{idPreferencia}")
    public void deletar (@PathVariable ("idPreferencia") Long idPreferencia){
        preferenciaBuscaService.deletar(idPreferencia);
    }

    @PutMapping ("/{idPreferencia}")
    public PreferenciaBusca alterar (@PathVariable ("idPreferencia") Long idPreferencia, @RequestBody PreferenciaBusca preferenciaBusca){
        return preferenciaBuscaService.alterar(idPreferencia, preferenciaBusca);
    }
}
