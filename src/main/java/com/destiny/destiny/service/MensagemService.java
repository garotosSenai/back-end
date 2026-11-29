package com.destiny.destiny.service;

import com.destiny.destiny.entity.Mensagem;
import com.destiny.destiny.repository.MensagemRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;

    public MensagemService(MensagemRepository mensagemRepository) {
        this.mensagemRepository = mensagemRepository;
    }

    public List<Mensagem> buscarMensagem() {
        List<Mensagem> mensagemList = new ArrayList<>();
        return mensagemRepository.findAll();
    }

    public Mensagem cadastrarMensagem(Mensagem mensagem) {
        return mensagemRepository.save(mensagem);
    }

    @Transactional
    public void alterarMensagem(@PathVariable Long idMensagem, @RequestBody Mensagem mensagem) {
        Mensagem m = mensagemRepository.getReferenceById(idMensagem);
        m.setIdMatch(mensagem.getIdMatch());
        m.setIdRemetente(mensagem.getIdRemetente());
        m.setConteudo(mensagem.getConteudo());
        m.setEnviadaEm(mensagem.getEnviadaEm());
        m.setVisualizadaEm(mensagem.getVisualizadaEm());
        mensagemRepository.save(m);
    }

    public void deletarMensagem(@PathVariable Long idMensagem) {
        mensagemRepository.deleteById(idMensagem);
    }
}