package com.destiny.destiny.controller;

import com.destiny.destiny.entity.Hobby;
import com.destiny.destiny.service.HobbyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/hobbys")
public class HobbyController {
    private final HobbyService hobbyService;

    public HobbyController(HobbyService hobbyService) {
        this.hobbyService = hobbyService;
    }

    @GetMapping
    public List<Hobby> buscarHobby() {
        return hobbyService.buscarHobby();
    }

    @PostMapping
    public Hobby cadastrarHobby(@RequestBody Hobby hobby) {
        return hobbyService.cadastrarHobby(hobby);
    }

    @PutMapping("/{id}")
    public Hobby alterarHobby(@PathVariable Long id, @RequestBody Hobby hobby) {
        return hobbyService.alterarHobby(id, hobby);
    }

    @DeleteMapping("/{id}")
    public void deletarHobby(@PathVariable Long id) {
        hobbyService.deletarHobby(id);
    }
}

