package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.Direccion;
import com.induztek.api.repository.ClienteRepository;
import com.induztek.api.repository.DireccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DireccionService {

    private final DireccionRepository repository;
    private final ClienteRepository clienteRepository;

    public DireccionService(DireccionRepository repository, ClienteRepository clienteRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
    }

    /** Si viene clienteId, devuelve solo las direcciones de ese cliente. */
    @Transactional(readOnly = true)
    public List<Direccion> findAll(Integer clienteId) {
        if (clienteId == null) {
            return repository.findAllByOrderByTextoAsc();
        }
        return repository.findAllByClienteIdOrderByTextoAsc(clienteId);
    }

    @Transactional(readOnly = true)
    public Direccion findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada: " + id));
    }

    @Transactional
    public Direccion create(Direccion datos) {
        validarCliente(datos.getClienteId());
        String texto = datos.getTexto().trim();
        if (repository.existsByClienteIdAndTextoIgnoreCase(datos.getClienteId(), texto)) {
            throw new ConflictException("El cliente ya tiene esa dirección: " + texto);
        }
        return repository.save(new Direccion(null, datos.getClienteId(), texto));
    }

    @Transactional
    public Direccion update(Integer id, Direccion datos) {
        Direccion actual = findById(id);
        validarCliente(datos.getClienteId());
        String texto = datos.getTexto().trim();
        if (repository.existsByClienteIdAndTextoIgnoreCaseAndIdNot(datos.getClienteId(), texto, id)) {
            throw new ConflictException("El cliente ya tiene esa dirección: " + texto);
        }
        actual.setClienteId(datos.getClienteId());
        actual.setTexto(texto);
        return repository.save(actual);
    }

    /** Si la dirección está en uso por una visita, MySQL lo rechaza y el manejador global responde 409. */
    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
        repository.flush();
    }

    private void validarCliente(Integer clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado: " + clienteId);
        }
    }
}