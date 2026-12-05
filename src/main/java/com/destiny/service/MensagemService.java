package com.destiny.service;

import com.destiny.entity.Mensagem;
import com.destiny.repository.MensagemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;

    public MensagemService(MensagemRepository mensagemRepository) {
        this.mensagemRepository = mensagemRepository;
    }

    public List<Mensagem> buscarMensagem (){
        return mensagemRepository.findAll();
    }

}
