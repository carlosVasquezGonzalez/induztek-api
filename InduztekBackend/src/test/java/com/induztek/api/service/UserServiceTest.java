package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.exception.UnauthorizedException;
import com.induztek.api.model.User;
import com.induztek.api.repository.TipoUsuarioRepository;
import com.induztek.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    @InjectMocks
    private UserService service;

    private User nuevoUsuario(String usuario, int tipoId) {
        User u = new User();
        u.setNombre("Andrés");
        u.setUsuario(usuario);
        u.setPassword("1234");
        u.setTipoUsuarioId(tipoId);
        return u;
    }

    @Test
    void login_credencialesCorrectas_devuelveElUsuario() {
        User u = nuevoUsuario("andres", 1);
        when(repository.findByUsuarioAndPassword("andres", "1234")).thenReturn(Optional.of(u));

        assertSame(u, service.login(" andres ", "1234"));
    }

    @Test
    void login_credencialesIncorrectas_lanzaUnauthorized() {
        when(repository.findByUsuarioAndPassword("andres", "mala")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> service.login("andres", "mala"));
    }

    @Test
    void findById_inexistente_lanzaResourceNotFound() {
        when(repository.findById(5)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(5));
    }

    @Test
    void create_usuarioNuevo_guardaConIdNulo() {
        User u = nuevoUsuario("andres", 1);
        u.setId(77);
        when(repository.existsByUsuarioIgnoreCase("andres")).thenReturn(false);
        when(tipoUsuarioRepository.existsById(1)).thenReturn(true);
        when(repository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User creado = service.create(u);

        assertNull(creado.getId());
    }

    @Test
    void create_usuarioDuplicado_lanzaConflict() {
        when(repository.existsByUsuarioIgnoreCase("andres")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(nuevoUsuario("andres", 1)));
        verify(repository, never()).save(any());
    }

    @Test
    void create_tipoDeUsuarioInexistente_lanzaResourceNotFound() {
        when(repository.existsByUsuarioIgnoreCase("andres")).thenReturn(false);
        when(tipoUsuarioRepository.existsById(9)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.create(nuevoUsuario("andres", 9)));
    }

    @Test
    void update_actualizaLosCampos() {
        User actual = nuevoUsuario("viejo", 1);
        when(repository.findById(3)).thenReturn(Optional.of(actual));
        when(repository.existsByUsuarioIgnoreCaseAndIdNot("nuevo", 3)).thenReturn(false);
        when(tipoUsuarioRepository.existsById(2)).thenReturn(true);
        when(repository.save(actual)).thenReturn(actual);

        User datos = nuevoUsuario("nuevo", 2);
        User resultado = service.update(3, datos);

        assertEquals("nuevo", resultado.getUsuario());
        assertEquals(2, resultado.getTipoUsuarioId());
    }

    @Test
    void delete_existente_loElimina() {
        User u = nuevoUsuario("andres", 1);
        when(repository.findById(3)).thenReturn(Optional.of(u));

        service.delete(3);

        verify(repository).delete(u);
    }
}
