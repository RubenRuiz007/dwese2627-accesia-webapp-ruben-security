package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Devuelve los roles cuyos ids estén en la colección indicada.
     * listAllRoles() ya está cubierto por findAll().
     */
    List<Role> findAllByIdIn(Collection<Long> ids);

    /**
     * Busca un rol por su nombre.
     *
     * @param name el nombre del rol a buscar.
     * @return un Optional que contiene el rol si se encuentra, o vacío si no existe.
     */
    Optional<Role> findByName(String name);
}
