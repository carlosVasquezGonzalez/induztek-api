package com.induztek.api.repository;

import com.induztek.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    List<User> findAllByOrderByNombreAsc();
    Optional<User> findByUsuarioAndPassword(String usuario, String password);
    boolean existsByUsuarioIgnoreCase(String usuario);
    boolean existsByUsuarioIgnoreCaseAndIdNot(String usuario, Integer id);
    boolean existsByTipoUsuarioId(Integer tipoUsuarioId);
}