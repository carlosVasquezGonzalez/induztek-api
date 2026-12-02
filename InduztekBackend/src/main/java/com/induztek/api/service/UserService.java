package com.induztek.api.service;

import com.induztek.api.exception.ConflictException;
import com.induztek.api.exception.ResourceNotFoundException;
import com.induztek.api.exception.UnauthorizedException;
import com.induztek.api.model.User;
import com.induztek.api.repository.TipoUsuarioRepository;
import com.induztek.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final TipoUsuarioRepository tipoUsuarioRepository;

    public UserService(UserRepository repository, TipoUsuarioRepository tipoUsuarioRepository) {
        this.repository = repository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public User findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public User login(String usuario, String password) {
        return repository.findByUsuarioAndPassword(usuario.trim(), password)
                .orElseThrow(() -> new UnauthorizedException("Usuario o contraseña incorrectos"));
    }

    @Transactional
    public User create(User user) {
        if (repository.existsByUsuarioIgnoreCase(user.getUsuario())) {
            throw new ConflictException("El usuario ya está registrado: " + user.getUsuario());
        }
        validarTipoUsuario(user.getTipoUsuarioId());
        user.setId(null);
        return repository.save(user);
    }

    @Transactional
    public User update(Integer id, User data) {
        User user = findById(id);
        if (repository.existsByUsuarioIgnoreCaseAndIdNot(data.getUsuario(), id)) {
            throw new ConflictException("El usuario ya está registrado: " + data.getUsuario());
        }
        validarTipoUsuario(data.getTipoUsuarioId());
        user.setNombre(data.getNombre());
        user.setUsuario(data.getUsuario());
        user.setPassword(data.getPassword());
        user.setProfileImageUri(data.getProfileImageUri());
        user.setTipoUsuarioId(data.getTipoUsuarioId());
        return repository.save(user);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    private void validarTipoUsuario(Integer tipoUsuarioId) {
        if (!tipoUsuarioRepository.existsById(tipoUsuarioId)) {
            throw new ResourceNotFoundException("Tipo de usuario no encontrado: " + tipoUsuarioId);
        }
    }
}