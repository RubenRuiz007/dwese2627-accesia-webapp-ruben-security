package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio de Establecimiento: contiene la lógica del CRUD de establecimientos.
 * El controlador llama a este servicio y el servicio llama al repositorio.
 */
public interface EstablecimientoService {

    /**
     * Devuelve una página con los establecimientos del usuario.
     *
     * @param email    email del usuario que ha iniciado sesión
     * @param pageable número de página, tamaño y ordenación
     * @return página con los establecimientos
     */
    Page<EstablecimientoDTO> list(String email, Pageable pageable);

    /**
     * Devuelve los datos de un establecimiento para rellenar el formulario de edición.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento
     * @return los datos del establecimiento
     */
    EstablecimientoUpdateDTO getForEdit(String email, Long id);

    /**
     * Crea un establecimiento nuevo y, si se adjunta, guarda su imagen.
     *
     * @param email      email del usuario que ha iniciado sesión
     * @param dto        datos del formulario de alta
     * @param imagenFile imagen del establecimiento (opcional)
     */
    void create(String email, EstablecimientoCreateDTO dto, MultipartFile imagenFile);

    /**
     * Actualiza un establecimiento que ya existe y, si se adjunta una imagen nueva, la cambia.
     *
     * @param email      email del usuario que ha iniciado sesión
     * @param dto        datos del formulario de edición
     * @param imagenFile imagen nueva (opcional)
     */
    void update(String email, EstablecimientoUpdateDTO dto, MultipartFile imagenFile);

    /**
     * Borra un establecimiento.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento que se quiere borrar
     */
    void delete(String email, Long id);

    /**
     * Devuelve el detalle de un establecimiento con sus tipos de entrada.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento
     * @return el detalle del establecimiento
     */
    EstablecimientoDetailDTO getDetail(String email, Long id);
}
