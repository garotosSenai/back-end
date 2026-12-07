package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Bloqueio;
import com.destiny.destiny.service.BloqueioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/bloqueios")
public class BloqueioController {

        private final BloqueioService bloqueioService;

        public BloqueioController(BloqueioService bloqueioService) {
            this.bloqueioService = bloqueioService;
        }

        @GetMapping
        public List<Bloqueio> buscar (){
            return bloqueioService.buscarBloqueio();
        }

        @PostMapping
        public Bloqueio cadastrar (@Valid @RequestBody Bloqueio bloqueio){
            return bloqueioService.cadastrarBloqueio(bloqueio);
        }

        @DeleteMapping ("/{idBloqueio}")
        public void deletar (@PathVariable Long idBloqueio){
            bloqueioService.deletarBloqueio(idBloqueio);
        }
}
