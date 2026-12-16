package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.Cliente;
import com.induztek.api.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void findAll_devuelveLosClientesOrdenados() {
        when(repository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(new Cliente(1, "Alfa"), new Cliente(2, "Beta")));

        List<Cliente> resultado = service.findAll();

        assertEquals(2, resultado.size());
        assertEquals("Alfa", resultado.get(0).getNombre());
    }

    @Test
    void findById_existente_devuelveElCliente() {
        when(repository.findById(1)).thenReturn(Optional.of(new Cliente(1, "Alfa")));

        assertEquals("Alfa", service.findById(1).getNombre());
    }

    @Test
    void findById_inexistente_lanzaResourceNotFound() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99));
    }

    @Test
    void create_quitaEspaciosYGuarda() {
        when(repository.existsByNombreIgnoreCase("Minera Sur")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(i -> {
            Cliente c = i.getArgument(0);
            c.setId(5);
            return c;
        });

        Cliente creado = service.create(new Cliente(null, "  Minera Sur  "));

        assertEquals(5, creado.getId());
        assertEquals("Minera Sur", creado.getNombre());
    }

    @Test
    void create_nombreDuplicado_lanzaConflict() {
        when(repository.existsByNombreIgnoreCase("Alfa")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(new Cliente(null, "Alfa")));
        verify(repository, never()).save(any());
    }

    @Test
    void update_cambiaElNombre() {
        Cliente actual = new Cliente(1, "Viejo");
        when(repository.findById(1)).thenReturn(Optional.of(actual));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Nuevo", 1)).thenReturn(false);
        when(repository.save(actual)).thenReturn(actual);

        Cliente resultado = service.update(1, new Cliente(null, "Nuevo"));

        assertEquals("Nuevo", resultado.getNombre());
    }

    @Test
    void update_nombreDeOtroCliente_lanzaConflict() {
        when(repository.findById(1)).thenReturn(Optional.of(new Cliente(1, "Viejo")));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Beta", 1)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.update(1, new Cliente(null, "Beta")));
    }

    @Test
    void delete_existente_eliminaYHaceFlush() {
        Cliente cliente = new Cliente(1, "Alfa");
        when(repository.findById(1)).thenReturn(Optional.of(cliente));

        service.delete(1);

        verify(repository).delete(cliente);
        verify(repository).flush();
    }

    @Test
    void delete_inexistente_lanzaResourceNotFound() {
        when(repository.findById(7)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(7));
        verify(repository, never()).delete(any());
    }
}
