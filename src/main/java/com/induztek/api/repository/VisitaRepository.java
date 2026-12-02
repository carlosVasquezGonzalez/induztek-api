package com.induztek.api.repository;

import com.induztek.api.model.Visita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitaRepository extends JpaRepository<Visita, Integer> {
    List<Visita> findAllByOrderByFechaDesc();
    List<Visita> findAllByTecnicoIdOrderByFechaDesc(Integer tecnicoId);
}