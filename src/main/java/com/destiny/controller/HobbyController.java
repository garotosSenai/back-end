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
    public List<Hobby> buscarHobby (){
        return hobbyService.buscarHobby();
    }

    @PostMapping
    public Hobby cadastrarHobby (@Valid @RequestBody Hobby hobby){
        return hobbyService.cadastrarHobby(hobby);
    }

    @DeleteMapping ("/{idHobby}")
    public void deletarHobby (@PathVariable ("idHobby") Long idHobby){
        hobbyService.deletarHobby(idHobby);
    }

    @PutMapping ("/{idHobby}")
    public Hobby alterarHobby (@Valid @PathVariable ("idHobby") Long idHobby, @RequestBody Hobby hobby){
        return hobbyService.alterarHobby(idHobby, hobby);
    }
}
