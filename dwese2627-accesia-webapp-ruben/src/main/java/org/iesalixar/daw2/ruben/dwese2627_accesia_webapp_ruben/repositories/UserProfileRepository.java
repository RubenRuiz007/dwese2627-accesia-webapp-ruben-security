package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /**
     * Busca el perfil por id. Como UserProfile usa @MapsId, su id es el mismo
     * que el id del User, así que equivale a buscar el perfil de un usuario.
     * Equivalente a: findByUserId(userId).
     */
    @Override
    Optional<UserProfile> findById(Long userId);

    /**
     * Comprueba si un usuario ya tiene perfil.
     * Equivalente a: existsUserProfileByUserId(userId).
     */
    boolean existsByUserId(Long userId);
}
