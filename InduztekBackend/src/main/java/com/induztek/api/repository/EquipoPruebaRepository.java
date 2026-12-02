package com.induztek.api.repository;

import com.induztek.api.model.EquipoPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipoPruebaRepository extends JpaRepository<EquipoPrueba, Integer> {
    List<EquipoPrueba> findAllByOrderByIdAsc();
    List<EquipoPrueba> findAllByVisitaIdOrderByIdAsc(Integer visitaId);
    void deleteByVisitaId(Integer visitaId);

    boolean existsByVisitaIdAndCodigoEquipoIgnoreCaseAndTipoEquipoIdAndTipoPruebaId(
            Integer visitaId, String codigoEquipo, Integer tipoEquipoId, Integer tipoPruebaId);

    boolean existsByVisitaIdAndCodigoEquipoIgnoreCaseAndTipoEquipoIdAndTipoPruebaIdAndIdNot(
            Integer visitaId, String codigoEquipo, Integer tipoEquipoId, Integer tipoPruebaId, Integer id);
}