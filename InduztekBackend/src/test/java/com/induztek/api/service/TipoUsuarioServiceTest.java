package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.model.TipoUsuario;
import com.induztek.api.repository.TipoUsuarioRepository;
import com.induztek.api.repository.UserRepository;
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
class TipoUsuarioServiceTest {

    @Mock
    private TipoUsuarioRepository repository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TipoUsuarioService service;

    @Test
    void findAll_devuelveLosTipos() {
        when(repository.findAllByOrderByIdAsc())
                .thenReturn(List.of(new TipoUsuario(1, "Gerente"), new TipoUsuario(2, "Técnico")));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void findById_inexistente_lanzaResourceNotFound() {
        when(repository.findById(9)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9));
    }

    @Test
    void create_guardaConElNombreSinEspacios() {
        when(repository.existsByTipoUsuarioIgnoreCase("Supervisor")).thenReturn(false);
        when(repository.save(any(TipoUsuario.class))).thenAnswer(i -> i.getArgument(0));

        TipoUsuario creado = service.create(new TipoUsuario(null, " Supervisor "));

        assertEquals("Supervisor", creado.getTipoUsuario());
    }

    @Test
    void create_duplicado_lanzaConflict() {
        when(repository.existsByTipoUsuarioIgnoreCase("Gerente")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(new TipoUsuario(null, "Gerente")));
        verify(repository, never()).save(any());
    }

    @Test
    void update_cambiaElNombre() {
        TipoUsuario actual = new TipoUsuario(2, "Tecnico");
        when(repository.findById(2)).thenReturn(Optional.of(actual));
        when(repository.existsByTipoUsuarioIgnoreCaseAndIdNot("Técnico", 2)).thenReturn(false);
        when(repository.save(actual)).thenReturn(actual);

        assertEquals("Técnico", service.update(2, new TipoUsuario(null, "Técnico")).getTipoUsuario());
    }

    @Test
    void delete_tipoEnUso_lanzaConflictYNoBorra() {
        TipoUsuario gerente = new TipoUsuario(1, "Gerente");
        when(repository.findById(1)).thenReturn(Optional.of(gerente));
        when(userRepository.existsByTipoUsuarioId(1)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.delete(1));
        verify(repository, never()).delete(any());
    }

    @Test
    void delete_tipoLibre_loElimina() {
        TipoUsuario libre = new TipoUsuario(3, "Visita");
        when(repository.findById(3)).thenReturn(Optional.of(libre));
        when(userRepository.existsByTipoUsuarioId(3)).thenReturn(false);

        service.delete(3);

        verify(repository).delete(libre);
    }
}
