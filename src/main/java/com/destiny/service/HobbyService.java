package com.destiny.service;

import com.destiny.entity.Hobby;
import com.destiny.repository.HobbyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HobbyService {

    private final HobbyRepository hobbyRepository;

    public HobbyService(HobbyRepository hobbyRepository) {
        this.hobbyRepository = hobbyRepository;
    }

    public List<Hobby> buscarHobby (){
        return hobbyRepository.findAll();
    }

    @Transactional
    public Hobby cadastrarHobby (Hobby hobby){
        hobby.setIdHobby(null);
        return hobbyRepository.save(hobby);
    }

    @Transactional
    public void deletarHobby (Long idHobby){
        Hobby hobbyExistente = hobbyRepository.findById(idHobby)
                .orElseThrow(() -> new RuntimeException("Hobby não encontrado"));
        hobbyRepository.delete(hobbyExistente);
    }

    @Transactional
    public Hobby alterarHobby (Long idHobby, Hobby hobby){
        Hobby hobbyExistente = hobbyRepository.findById(idHobby)
                .orElseThrow(() -> new RuntimeException("Hobby não encontrado"));
        hobbyExistente.setNome(hobby.getNome());
        hobbyExistente.setCategoria(hobby.getCategoria());
        hobbyExistente.setDescricao(hobby.getDescricao());
        return hobbyRepository.save(hobbyExistente);
    }
}
