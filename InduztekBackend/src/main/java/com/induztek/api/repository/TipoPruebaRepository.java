package com.induztek.api.repository;

import com.induztek.api.model.TipoPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TipoPruebaRepository extends JpaRepository<TipoPrueba, Integer> {
    List<TipoPrueba> findAllByOrderByNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
}