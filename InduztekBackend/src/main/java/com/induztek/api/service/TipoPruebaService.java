package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.TipoPrueba;
import com.induztek.api.repository.TipoPruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoPruebaService {

    private final TipoPruebaRepository repository;

    public TipoPruebaService(TipoPruebaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TipoPrueba> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public TipoPrueba findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de prueba no encontrado: " + id));
    }

    @Transactional
    public TipoPrueba create(TipoPrueba datos) {
        String nombre = datos.getNombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe: " + nombre);
        }
        return repository.save(new TipoPrueba(null, nombre));
    }

    @Transactional
    public TipoPrueba update(Integer id, TipoPrueba datos) {
        TipoPrueba actual = findById(id);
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