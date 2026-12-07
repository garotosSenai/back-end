package com.destiny.destiny.service;

import com.destiny.destiny.entity.Hobby;
import com.destiny.destiny.repository.HobbyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
    public class HobbyService {
    private final HobbyRepository hobbyRepository;

    public HobbyService(HobbyRepository hobbyRepository) {
        this.hobbyRepository = hobbyRepository;
    }

    public List<Hobby> buscarHobby() {
        return hobbyRepository.findAll();
    }

    public Hobby cadastrarHobby(Hobby hobby) {
        if (hobby.getNome() == null || hobby.getNome().isBlank()) {
            throw new RuntimeException("O nome do hobby é obrigatório");
        }
        boolean existe = hobbyRepository.findAll().stream()
                .anyMatch(h -> hobby.getNome().equalsIgnoreCase(h.getNome()));
        if (existe) {
            throw new RuntimeException("Já existe um hobby com esse nome");
        }
        hobby.setIdHobby(null);
        return hobbyRepository.save(hobby);
    }

    public Hobby alterarHobby(Long idHobby, Hobby hobby) {
        Hobby h = hobbyRepository.findById(idHobby)
                .orElseThrow(() -> new RuntimeException("Hobby não encontrado"));
        if (hobby.getNome() == null || hobby.getNome().isBlank()) {
            throw new RuntimeException("O nome do hobby é obrigatório");
        }
        boolean existe = hobbyRepository.findAll().stream()
                .anyMatch(x -> hobby.getNome().equalsIgnoreCase(x.getNome())
                        && !x.getIdHobby().equals(idHobby));
        if (existe) {
            throw new RuntimeException("Já existe um hobby com esse nome");
        }
        h.setNome(hobby.getNome());
        h.setCategoria(hobby.getCategoria());
        h.setDescricao(hobby.getDescricao());
        return hobbyRepository.save(h);
    }

    public void deletarHobby(Long idHobby) {
        if (!hobbyRepository.existsById(idHobby)) {
            throw new RuntimeException("Hobby não encontrado");
        }
        hobbyRepository.deleteById(idHobby);
    }
}

