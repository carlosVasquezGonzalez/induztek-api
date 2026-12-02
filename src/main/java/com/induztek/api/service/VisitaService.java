package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.Cliente;
import com.induztek.api.model.Direccion;
import com.induztek.api.model.User;
import com.induztek.api.model.Visita;
import com.induztek.api.repository.ClienteRepository;
import com.induztek.api.repository.DireccionRepository;
import com.induztek.api.repository.EquipoPruebaRepository;
import com.induztek.api.repository.UserRepository;
import com.induztek.api.repository.VisitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VisitaService {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VisitaRepository repository;
    private final EquipoPruebaRepository equipoRepository;
    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final UserRepository userRepository;

    public VisitaService(VisitaRepository repository,
                         EquipoPruebaRepository equipoRepository,
                         ClienteRepository clienteRepository,
                         DireccionRepository direccionRepository,
                         UserRepository userRepository) {
        this.repository = repository;
        this.equipoRepository = equipoRepository;
        this.clienteRepository = clienteRepository;
        this.direccionRepository = direccionRepository;
        this.userRepository = userRepository;
    }

    /** Gerente: todas las visitas. Técnico: solo las suyas (tecnicoId). */
    @Transactional(readOnly = true)
    public List<Visita> findAll(Integer tecnicoId) {
        if (tecnicoId == null) {
            return repository.findAllByOrderByFechaDesc();
        }
        return repository.findAllByTecnicoIdOrderByFechaDesc(tecnicoId);
    }

    @Transactional(readOnly = true)
    public Visita findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visita no encontrada: " + id));
    }

    @Transactional
    public Visita create(Visita datos) {
        Cliente cliente = buscarCliente(datos.getClienteId());
        Direccion direccion = buscarDireccion(datos.getDireccionId(), cliente);
        User tecnico = userRepository.findById(datos.getTecnicoId())
                .orElseThrow(() -> new ResourceNotFoundException("Técnico no encontrado: " + datos.getTecnicoId()));

        Visita visita = new Visita();
        visita.setClienteId(cliente.getId());
        visita.setDireccionId(direccion.getId());
        visita.setTecnicoId(tecnico.getId());
        visita.setFecha(datos.getFecha() != null ? datos.getFecha() : System.currentTimeMillis());
        visita.setClienteNombre(cliente.getNombre());
        visita.setDireccionTexto(direccion.getTexto());
        visita.setTecnicoNombre(tecnico.getNombre());
        visita.setFechaTexto(formatearFecha(visita.getFecha()));
        return repository.save(visita);
    }

    /** Igual que en la app: se puede cambiar el cliente y la dirección; la fecha y el técnico se mantienen. */
    @Transactional
    public Visita update(Integer id, Visita datos) {
        Visita visita = findById(id);
        Cliente cliente = buscarCliente(datos.getClienteId());
        Direccion direccion = buscarDireccion(datos.getDireccionId(), cliente);

        visita.setClienteId(cliente.getId());
        visita.setDireccionId(direccion.getId());
        visita.setClienteNombre(cliente.getNombre());
        visita.setDireccionTexto(direccion.getTexto());
        return repository.save(visita);
    }

    /** Se borran primero los equipos de la visita y luego la visita. */
    @Transactional
    public void delete(Integer id) {
        Visita visita = findById(id);
        equipoRepository.deleteByVisitaId(id);
        repository.delete(visita);
    }

    private Cliente buscarCliente(Integer clienteId) {
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + clienteId));
    }

    private Direccion buscarDireccion(Integer direccionId, Cliente cliente) {
        Direccion direccion = direccionRepository.findById(direccionId)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada: " + direccionId));
        if (!direccion.getClienteId().equals(cliente.getId())) {
            throw new ConflictException("La dirección no pertenece al cliente seleccionado");
        }
        return direccion;
    }

    private String formatearFecha(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZONA).format(FORMATO);
    }
}