package com.destiny.destiny.repository;

import com.destiny.destiny.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    boolean existsByIdUsuario1AndIdUsuario2(Long idUsuario1, Long idUsuario2);
}
