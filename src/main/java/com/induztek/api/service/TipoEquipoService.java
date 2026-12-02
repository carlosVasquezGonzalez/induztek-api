package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.TipoEquipo;
import com.induztek.api.repository.TipoEquipoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoEquipoService {

    private final TipoEquipoRepository repository;

    public TipoEquipoService(TipoEquipoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TipoEquipo> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public TipoEquipo findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de equipo no encontrado: " + id));
    }

    @Transactional
    public TipoEquipo create(TipoEquipo datos) {
        String nombre = datos.getNombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe: " + nombre);
        }
        return repository.save(new TipoEquipo(null, nombre));
    }

    @Transactional
    public TipoEquipo update(Integer id, TipoEquipo datos) {
        TipoEquipo actual = findById(id);
        String nombre = datos.getNombre().trim();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe: " + nombre);
        }
        actual.setNombre(nombre);
        return repository.save(actual);
    }

    /** Si el registro esta en uso (clave foranea), MySQL lo rechaza y el manejador global responde 409. */
    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
        repository.flush();
    }
}