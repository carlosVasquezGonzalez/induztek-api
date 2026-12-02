package com.induztek.api.repository;

import com.induztek.api.model.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DireccionRepository extends JpaRepository<Direccion, Integer> {
    List<Direccion> findAllByOrderByTextoAsc();
    List<Direccion> findAllByClienteIdOrderByTextoAsc(Integer clienteId);
    boolean existsByClienteIdAndTextoIgnoreCase(Integer clienteId, String texto);
    boolean existsByClienteIdAndTextoIgnoreCaseAndIdNot(Integer clienteId, String texto, Integer id);
}