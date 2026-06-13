package com.wodboard.repository;

import com.wodboard.entity.Usuario;
import com.wodboard.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    long countByRol(Rol rol);
}
