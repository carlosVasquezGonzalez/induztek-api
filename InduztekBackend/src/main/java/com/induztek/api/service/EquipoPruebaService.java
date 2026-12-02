package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.EquipoPrueba;
import com.induztek.api.model.TipoEquipo;
import com.induztek.api.model.TipoPrueba;
import com.induztek.api.repository.EquipoPruebaRepository;
import com.induztek.api.repository.TipoEquipoRepository;
import com.induztek.api.repository.TipoPruebaRepository;
import com.induztek.api.repository.VisitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipoPruebaService {

    private final EquipoPruebaRepository repository;
    private final VisitaRepository visitaRepository;
    private final TipoEquipoRepository tipoEquipoRepository;
    private final TipoPruebaRepository tipoPruebaRepository;

    public EquipoPruebaService(EquipoPruebaRepository repository,
                               VisitaRepository visitaRepository,
                               TipoEquipoRepository tipoEquipoRepository,
                               TipoPruebaRepository tipoPruebaRepository) {
        this.repository = repository;
        this.visitaRepository = visitaRepository;
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.tipoPruebaRepository = tipoPruebaRepository;
    }

    /** Si viene visitaId, devuelve solo los equipos de esa visita. */
    @Transactional(readOnly = true)
    public List<EquipoPrueba> findAll(Integer visitaId) {
        if (visitaId == null) {
            return repository.findAllByOrderByIdAsc();
        }
        return repository.findAllByVisitaIdOrderByIdAsc(visitaId);
    }

    @Transactional(readOnly = true)
    public EquipoPrueba findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipo no encontrado: " + id));
    }

    @Transactional
    public EquipoPrueba create(EquipoPrueba datos) {
        EquipoPrueba nuevo = new EquipoPrueba();
        aplicar(nuevo, datos, null);
        return repository.save(nuevo);
    }

    @Transactional
    public EquipoPrueba update(Integer id, EquipoPrueba datos) {
        EquipoPrueba actual = findById(id);
        aplicar(actual, datos, id);
        return repository.save(actual);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    /**
     * Valida los datos y los copia al equipo. idActual es null al crear.
     * Un mismo equipo (código + tipo de equipo + tipo de prueba) no se repite dentro de una visita.
     */
    private void aplicar(EquipoPrueba destino, EquipoPrueba datos, Integer idActual) {
        if (!visitaRepository.existsById(datos.getVisitaId())) {
            throw new ResourceNotFoundException("Visita no encontrada: " + datos.getVisitaId());
        }
        TipoEquipo tipoEquipo = tipoEquipoRepository.findById(datos.getTipoEquipoId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de equipo no encontrado: " + datos.getTipoEquipoId()));
        TipoPrueba tipoPrueba = tipoPruebaRepository.findById(datos.getTipoPruebaId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de prueba no encontrado: " + datos.getTipoPruebaId()));

        String codigo = datos.getCodigoEquipo().trim();
        boolean repetido = (idActual == null)
                ? repository.existsByVisitaIdAndCodigoEquipoIgnoreCaseAndTipoEquipoIdAndTipoPruebaId(
                        datos.getVisitaId(), codigo, tipoEquipo.getId(), tipoPrueba.getId())
                : repository.existsByVisitaIdAndCodigoEquipoIgnoreCaseAndTipoEquipoIdAndTipoPruebaIdAndIdNot(
                        datos.getVisitaId(), codigo, tipoEquipo.getId(), tipoPrueba.getId(), idActual);
        if (repetido) {
            throw new ConflictException("Ese equipo ya tiene registrada esa prueba en la visita");
        }

        destino.setVisitaId(datos.getVisitaId());
        destino.setCodigoEquipo(codigo);
        destino.setTipoEquipoId(tipoEquipo.getId());
        destino.setTipoEquipoNombre(tipoEquipo.getNombre());
        destino.setTipoPruebaId(tipoPrueba.getId());
        destino.setTipoPruebaNombre(tipoPrueba.getNombre());
        destino.setResultado(datos.getResultado().trim());
        destino.setObservaciones(datos.getObservaciones() == null ? null : datos.getObservaciones().trim());
        destino.setImageUri(datos.getImageUri());
    }
}