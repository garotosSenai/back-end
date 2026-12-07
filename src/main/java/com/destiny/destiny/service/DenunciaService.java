package com.destiny.destiny.service;


import com.destiny.destiny.entity.Denuncia;
import com.destiny.destiny.entity.enums.StatusDenuncia;
import com.destiny.destiny.repository.DenunciaRepository;
import com.destiny.destiny.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DenunciaService {

    private final DenunciaRepository denunciaRepository;
    private final UsuarioRepository usuarioRepository;

    public DenunciaService(DenunciaRepository denunciaRepository, UsuarioRepository usuarioRepository) {
        this.denunciaRepository = denunciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Denuncia> buscarDenuncia (){
        return denunciaRepository.findAll();
    }

    public Denuncia cadastrarDenuncia (Denuncia denuncia){
        if (denuncia.getIdDenunciante() == null || denuncia.getIdDenunciado() == null){
            throw new RuntimeException("Informe um idDenunciante e idDenunciado");
        }
        if (!usuarioRepository.existsById(denuncia.getIdDenunciado())){
            throw new RuntimeException("Usuário não encontrado");
        }
        if (!usuarioRepository.existsById(denuncia.getIdDenunciante())){
            throw new RuntimeException("Usuário não encontrado");
        }
        denuncia.setStatus(StatusDenuncia.PENDENTE);
        denuncia.setIdDenuncia(null);
        denuncia.setCriadoEm(LocalDateTime.now());
        return denunciaRepository.save(denuncia);
    }



    public Denuncia alterarDenuncia (Long idDenuncia, Denuncia denuncia){
        Denuncia d = denunciaRepository.findById(idDenuncia).orElseThrow(() -> new RuntimeException("Denúncia não encontrada"));
        if (d.getStatus() != StatusDenuncia.PENDENTE){
            throw new RuntimeException("Não é possível alterar denúncias que já estão em análise");
        }
        d.setMotivo(denuncia.getMotivo());
        d.setDescricao(denuncia.getDescricao());
        return denunciaRepository.save(d);
    }

    public void deletarDenuncia (Long idDenuncia){
        Denuncia d = denunciaRepository.findById(idDenuncia).orElseThrow(() -> new RuntimeException("Denúncia não encontrada"));
        if (d.getStatus() != StatusDenuncia.PENDENTE){
            throw new RuntimeException("Não é possível remover denúncia já em análise");
        }
        denunciaRepository.delete(d);
    }
}