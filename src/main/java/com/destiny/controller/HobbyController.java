package com.destiny.controller;

import com.destiny.entity.Hobby;
import com.destiny.service.HobbyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("hobbies")
public class HobbyController {

    private final HobbyService hobbyService;

    public HobbyController(HobbyService hobbyService) {
        this.hobbyService = hobbyService;
    }

    @GetMapping
    public List<Hobby> buscar (){
        return hobbyService.buscarHobby();
    }

    @PostMapping
    public Hobby cadastrar (@Valid @RequestBody Hobby hobby){
        return hobbyService.cadastrarHobby(hobby);
    }

    @DeleteMapping ("/{idHobby}")
    public void deletar (@PathVariable ("idHobby") Long idHobby){
        hobbyService.deletarHobby(idHobby);
    }

    @PutMapping ("/{idHobby}")
    public Hobby alterar (@PathVariable ("idHobby") Long idHobby, @Valid @RequestBody Hobby hobby){
        return hobbyService.alterarHobby(idHobby, hobby);
    }
}
