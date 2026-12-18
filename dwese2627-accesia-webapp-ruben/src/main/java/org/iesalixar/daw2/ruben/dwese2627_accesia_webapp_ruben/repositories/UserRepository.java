package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca por id.
     * Equivalente a: getUserById(id), pero usando Optional para evitar null.
     */
    @Override
    Optional<User> findById(Long id);

    /**
     * Busca un usuario por su email cargando también sus roles.
     */
    @EntityGraph(attributePaths = "roles")
    Optional<User> findByEmail(String email);

    /**
     * Localiza un usuario por email (ignorando mayúsculas/minúsculas) y asegura que sus roles
     * queden cargados en la misma consulta.
     *
     * @param email email del usuario (usado como identificador/username del sistema).
     * @return java.util.Optional con el usuario y sus roles; Optional.empty() si no existe.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Comprueba si existe un usuario con el email indicado.
     * Equivalente a: existsUserByUsername(username). La entidad User no tiene
     * campo username: el identificador de acceso es el email.
     */
    boolean existsByEmail(String email);

    /**
     * Comprueba si existe un usuario con el email indicado excluyendo un id.
     * Equivalente a: existsUserByUsernameAndNotId(username, id).
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
