package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.TipoEntrada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repositorio de TipoEntrada: define las operaciones de acceso a la base de datos para los tipos de entrada.
 * Sigue el mismo modelo que ProvinceRepository del proyecto ticket-logger (lado N de la relación).
 */
public interface TipoEntradaRepository extends JpaRepository<TipoEntrada, Long> {

    /**
     * Devuelve una página con los tipos de entrada de los establecimientos de un usuario.
     * Con EntityGraph el establecimiento de cada tipo viene cargado en la misma consulta.
     *
     * @param email    email del usuario
     * @param pageable número de página, tamaño y ordenación
     * @return página con los tipos de entrada de ese usuario
     */
    @EntityGraph(attributePaths = "establecimiento")
    Page<TipoEntrada> findByEstablecimientoUserEmail(String email, Pageable pageable);

    /**
     * Busca un tipo de entrada por su id y trae también su establecimiento en la misma consulta (JOIN FETCH).
     *
     * @param id id del tipo de entrada
     * @return un Optional con el tipo de entrada y su establecimiento, o vacío si no existe
     */
    @Query("SELECT t FROM TipoEntrada t JOIN FETCH t.establecimiento WHERE t.id = :id")
    Optional<TipoEntrada> findByIdWithEstablecimiento(@Param("id") Long id);

    /**
     * Comprueba si el establecimiento ya tiene un tipo de entrada con ese nombre (se usa al crear).
     *
     * @param nombre            nombre que se quiere comprobar
     * @param establecimientoId id del establecimiento
     * @return true si ya existe un tipo de entrada con ese nombre en ese establecimiento
     */
    boolean existsByNombreAndEstablecimientoId(String nombre, Long establecimientoId);

    /**
     * Comprueba si el establecimiento tiene otro tipo de entrada con ese nombre,
     * sin contar el que se está editando (se usa al actualizar).
     *
     * @param nombre            nombre que se quiere comprobar
     * @param establecimientoId id del establecimiento
     * @param id                id del tipo de entrada que se está editando
     * @return true si otro tipo de entrada del establecimiento ya usa ese nombre
     */
    boolean existsByNombreAndEstablecimientoIdAndIdNot(String nombre, Long establecimientoId, Long id);
}
