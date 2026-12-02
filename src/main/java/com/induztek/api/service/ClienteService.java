package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.Cliente;
import com.induztek.api.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Cliente> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Cliente findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
    }

    @Transactional
    public Cliente create(Cliente datos) {
        String nombre = datos.getNombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe: " + nombre);
        }
        return repository.save(new Cliente(null, nombre));
    }

    @Transactional
    public Cliente update(Integer id, Cliente datos) {
        Cliente actual = findById(id);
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