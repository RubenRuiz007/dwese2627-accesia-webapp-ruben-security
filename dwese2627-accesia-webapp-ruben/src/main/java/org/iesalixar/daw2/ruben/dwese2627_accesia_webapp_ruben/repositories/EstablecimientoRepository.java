package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.Establecimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Establecimiento: define las operaciones de acceso a la base de datos para los establecimientos.
 * Sigue el mismo modelo que RegionRepository del proyecto ticket-logger (lado 1 de la relación).
 */
public interface EstablecimientoRepository extends JpaRepository<Establecimiento, Long> {

    /**
     * Devuelve una página con los establecimientos de un usuario.
     *
     * @param email    email del usuario
     * @param pageable número de página, tamaño y ordenación
     * @return página con los establecimientos de ese usuario
     */
    Page<Establecimiento> findByUserEmail(String email, Pageable pageable);

    /**
     * Devuelve todos los establecimientos de un usuario (se usa para el desplegable de tipos de entrada).
     *
     * @param email email del usuario
     * @param sort  campo por el que se ordena
     * @return lista con los establecimientos de ese usuario
     */
    List<Establecimiento> findByUserEmail(String email, Sort sort);

    /**
     * Busca un establecimiento por su id y trae también sus tipos de entrada en la misma consulta (JOIN FETCH).
     *
     * @param id id del establecimiento
     * @return un Optional con el establecimiento y sus tipos de entrada, o vacío si no existe
     */
    @Query("SELECT DISTINCT e FROM Establecimiento e LEFT JOIN FETCH e.tiposEntrada WHERE e.id = :id")
    Optional<Establecimiento> findByIdWithTiposEntrada(@Param("id") Long id);

    /**
     * Comprueba si ya existe un establecimiento con ese nombre en esa dirección (se usa al crear).
     *
     * @param nombre    nombre que se quiere comprobar
     * @param direccion dirección que se quiere comprobar
     * @return true si ya existe un establecimiento con ese nombre y esa dirección
     */
    boolean existsByNombreAndDireccion(String nombre, String direccion);

    /**
     * Comprueba si existe otro establecimiento con ese nombre y esa dirección sin contar el que se está editando
     * (se usa al actualizar).
     *
     * @param nombre    nombre que se quiere comprobar
     * @param direccion dirección que se quiere comprobar
     * @param id        id del establecimiento que se está editando
     * @return true si otro establecimiento ya usa ese nombre y esa dirección
     */
    boolean existsByNombreAndDireccionAndIdNot(String nombre, String direccion, Long id);

    /**
     * Comprueba si un usuario tiene establecimientos (se usa antes de borrar el usuario).
     *
     * @param userId id del usuario
     * @return true si tiene algún establecimiento
     */
    boolean existsByUserId(Long userId);
}
