package com.destiny.destiny.repository;


import com.destiny.destiny.entity.Interacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InteracaoRepository extends JpaRepository<Interacao, Long> {
}