package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio de TipoEntrada: contiene la lógica del CRUD de tipos de entrada.
 * El controlador llama a este servicio y el servicio llama a los repositorios.
 */
public interface TipoEntradaService {

    /**
     * Devuelve una página con los tipos de entrada del usuario.
     *
     * @param email    email del usuario que ha iniciado sesión
     * @param pageable número de página, tamaño y ordenación
     * @return página con los tipos de entrada
     */
    Page<TipoEntradaDTO> list(String email, Pageable pageable);

    /**
     * Devuelve los establecimientos del usuario (se usa para el desplegable del formulario de tipos de entrada).
     *
     * @param email email del usuario que ha iniciado sesión
     * @return lista con los establecimientos del usuario
     */
    List<EstablecimientoDTO> listEstablecimientosForSelect(String email);

    /**
     * Devuelve los datos de un tipo de entrada para rellenar el formulario de edición.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada
     * @return los datos del tipo de entrada
     */
    TipoEntradaUpdateDTO getForEdit(String email, Long id);

    /**
     * Crea un tipo de entrada nuevo.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param dto datos del formulario de alta
     */
    void create(String email, TipoEntradaCreateDTO dto);

    /**
     * Actualiza un tipo de entrada que ya existe.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param dto datos del formulario de edición
     */
    void update(String email, TipoEntradaUpdateDTO dto);

    /**
     * Borra un tipo de entrada.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada que se quiere borrar
     */
    void delete(String email, Long id);

    /**
     * Devuelve el detalle de un tipo de entrada con su establecimiento.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada
     * @return el detalle del tipo de entrada
     */
    TipoEntradaDetailDTO getDetail(String email, Long id);
}
