package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaUpdateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.Establecimiento;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.TipoEntrada;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidDataException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers.EstablecimientoMapper;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers.TipoEntradaMapper;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.EstablecimientoRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.TipoEntradaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de TipoEntrada.
 * Usa los repositorios para acceder a la base de datos y devuelve DTOs al controlador.
 */
@Service
@Transactional
public class TipoEntradaServiceImpl implements TipoEntradaService {

    private static final Logger logger = LoggerFactory.getLogger(TipoEntradaServiceImpl.class);

    /**
     * Repositorio de tipos de entrada.
     */
    @Autowired
    private TipoEntradaRepository tipoEntradaRepository;

    /**
     * Repositorio de establecimientos. Hace falta para cargar el establecimiento real al crear o editar un tipo de entrada.
     */
    @Autowired
    private EstablecimientoRepository establecimientoRepository;

    /**
     * Devuelve una página con los tipos de entrada del usuario.
     *
     * @param email    email del usuario que ha iniciado sesión
     * @param pageable número de página, tamaño y ordenación
     * @return página con los tipos de entrada
     */
    @Override
    @Transactional(readOnly = true)
    public Page<TipoEntradaDTO> list(String email, Pageable pageable) {
        logger.info("Listando los tipos de entrada de {} con paginación: {}", email, pageable);

        Page<TipoEntradaDTO> tipos = tipoEntradaRepository.findByEstablecimientoUserEmail(email, pageable)
                .map(TipoEntradaMapper::toDTO);

        logger.info("Se han obtenido {} tipos de entrada de un total de {}.",
                tipos.getNumberOfElements(), tipos.getTotalElements());

        return tipos;
    }

    /**
     * Devuelve los establecimientos del usuario, ordenados por nombre, para el desplegable del formulario.
     *
     * @param email email del usuario que ha iniciado sesión
     * @return lista con los establecimientos del usuario
     */
    @Override
    @Transactional(readOnly = true)
    public List<EstablecimientoDTO> listEstablecimientosForSelect(String email) {
        logger.info("Listando los establecimientos de {} para el desplegable.", email);

        List<Establecimiento> establecimientos = establecimientoRepository.findByUserEmail(email, Sort.by("nombre"));

        return EstablecimientoMapper.toDTOList(establecimientos);
    }

    /**
     * Devuelve los datos de un tipo de entrada para rellenar el formulario de edición.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada
     * @return los datos del tipo de entrada
     * @throws ResourceNotFoundException si el tipo de entrada no existe
     * @throws AccessDeniedException si el tipo de entrada es de otro usuario (error 403)
     */
    @Override
    @Transactional(readOnly = true)
    public TipoEntradaUpdateDTO getForEdit(String email, Long id) {
        logger.info("Obteniendo el tipo de entrada con ID {} para editar.", id);

        TipoEntrada tipo = tipoEntradaRepository.findByIdWithEstablecimiento(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el tipo de entrada con ID {}", id);
                    return new ResourceNotFoundException("tipoEntrada", "id", id);
                });

        // Solo el dueño del establecimiento puede editarlo
        checkOwner(tipo.getEstablecimiento(), email);

        return TipoEntradaMapper.toUpdateDTO(tipo);
    }

    /**
     * Crea un tipo de entrada nuevo comprobando que el establecimiento existe
     * y que no tiene ya otro tipo de entrada con el mismo nombre.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param dto datos del formulario de alta
     * @throws DuplicateResourceException si el establecimiento ya tiene un tipo de entrada con ese nombre
     * @throws ResourceNotFoundException  si el establecimiento elegido no existe
     * @throws AccessDeniedException      si el establecimiento elegido es de otro usuario (error 403)
     * @throws InvalidDataException       si el cupo es mayor que el aforo del establecimiento
     */
    @Override
    public void create(String email, TipoEntradaCreateDTO dto) {
        logger.info("Creando tipo de entrada con nombre {}", dto.getNombre());

        // El establecimiento elegido también tiene que ser del usuario
        Establecimiento establecimiento = findEstablecimiento(dto.getEstablecimientoId());
        checkOwner(establecimiento, email);

        // El cupo no puede ser mayor que el aforo del establecimiento
        validateCupo(dto.getCupo(), establecimiento);

        if (tipoEntradaRepository.existsByNombreAndEstablecimientoId(dto.getNombre().trim(), dto.getEstablecimientoId())) {
            logger.warn("El establecimiento {} ya tiene un tipo de entrada {}.", dto.getEstablecimientoId(), dto.getNombre());
            throw new DuplicateResourceException("tipoEntrada", "nombre", dto.getNombre());
        }

        TipoEntrada tipo = TipoEntradaMapper.toEntity(dto);
        tipo.setEstablecimiento(establecimiento);
        tipoEntradaRepository.save(tipo);

        logger.info("Tipo de entrada creado con ID {}", tipo.getId());
    }

    /**
     * Actualiza un tipo de entrada comprobando que existe, que el establecimiento existe
     * y que ese establecimiento no tiene otro tipo de entrada con el mismo nombre.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param dto datos del formulario de edición
     * @throws DuplicateResourceException si el establecimiento ya tiene otro tipo de entrada con ese nombre
     * @throws ResourceNotFoundException  si el tipo de entrada o el establecimiento no existen
     * @throws AccessDeniedException si el tipo de entrada es de otro usuario (error 403)
     * @throws InvalidDataException       si el cupo es mayor que el aforo del establecimiento
     */
    @Override
    public void update(String email, TipoEntradaUpdateDTO dto) {
        logger.info("Actualizando tipo de entrada con ID {}", dto.getId());

        TipoEntrada tipo = tipoEntradaRepository.findByIdWithEstablecimiento(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("No se encontró el tipo de entrada con ID {}", dto.getId());
                    return new ResourceNotFoundException("tipoEntrada", "id", dto.getId());
                });

        // Solo el dueño del establecimiento puede editarlo
        checkOwner(tipo.getEstablecimiento(), email);

        // El establecimiento elegido también tiene que ser del usuario
        Establecimiento establecimiento = findEstablecimiento(dto.getEstablecimientoId());
        checkOwner(establecimiento, email);

        // El cupo no puede ser mayor que el aforo del establecimiento
        validateCupo(dto.getCupo(), establecimiento);

        if (tipoEntradaRepository.existsByNombreAndEstablecimientoIdAndIdNot(
                dto.getNombre().trim(), dto.getEstablecimientoId(), dto.getId())) {
            logger.warn("El establecimiento {} ya tiene un tipo de entrada {}.", dto.getEstablecimientoId(), dto.getNombre());
            throw new DuplicateResourceException("tipoEntrada", "nombre", dto.getNombre());
        }

        TipoEntradaMapper.copyToExistingEntity(dto, tipo);
        tipo.setEstablecimiento(establecimiento);
        tipoEntradaRepository.save(tipo);

        logger.info("Tipo de entrada con ID {} actualizado.", tipo.getId());
    }

    /**
     * Borra un tipo de entrada comprobando antes que existe.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada que se quiere borrar
     * @throws ResourceNotFoundException si el tipo de entrada no existe
     * @throws AccessDeniedException si el tipo de entrada es de otro usuario (error 403)
     */
    @Override
    public void delete(String email, Long id) {
        logger.info("Eliminando el tipo de entrada con ID {}", id);

        TipoEntrada tipo = tipoEntradaRepository.findByIdWithEstablecimiento(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el tipo de entrada con ID {}", id);
                    return new ResourceNotFoundException("tipoEntrada", "id", id);
                });

        // Solo el dueño del establecimiento puede borrarlo
        checkOwner(tipo.getEstablecimiento(), email);

        tipoEntradaRepository.deleteById(id);

        logger.info("Tipo de entrada con ID {} eliminado.", id);
    }

    /**
     * Devuelve el detalle de un tipo de entrada con su establecimiento.
     * Se hace dentro de la transacción para que el establecimiento (LAZY) se pueda cargar.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del tipo de entrada
     * @return el detalle del tipo de entrada
     * @throws ResourceNotFoundException si el tipo de entrada no existe
     * @throws AccessDeniedException si el tipo de entrada es de otro usuario (error 403)
     */
    @Override
    @Transactional(readOnly = true)
    public TipoEntradaDetailDTO getDetail(String email, Long id) {
        logger.info("Obteniendo el detalle del tipo de entrada con ID {}", id);

        TipoEntrada tipo = tipoEntradaRepository.findByIdWithEstablecimiento(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el tipo de entrada con ID {}", id);
                    return new ResourceNotFoundException("tipoEntrada", "id", id);
                });

        // Solo el dueño del establecimiento puede verlo
        checkOwner(tipo.getEstablecimiento(), email);

        return TipoEntradaMapper.toDetailDTO(tipo);
    }

    /**
     * Busca el establecimiento por su id y lanza una excepción si no existe.
     *
     * @param establecimientoId id del establecimiento elegido en el formulario
     * @return el establecimiento encontrado
     * @throws ResourceNotFoundException si el establecimiento no existe
     */
    private Establecimiento findEstablecimiento(Long establecimientoId) {
        if (establecimientoId == null) {
            throw new ResourceNotFoundException("establecimiento", "id", establecimientoId);
        }
        return establecimientoRepository.findById(establecimientoId)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el establecimiento con ID {}", establecimientoId);
                    return new ResourceNotFoundException("establecimiento", "id", establecimientoId);
                });
    }

    /**
     * Comprueba que el cupo de entradas no sea mayor que el aforo máximo del establecimiento elegido.
     *
     * @param cupo            cupo escrito en el formulario (puede venir vacío)
     * @param establecimiento establecimiento elegido en el desplegable
     * @throws InvalidDataException si el cupo es mayor que el aforo
     */
    private void validateCupo(Integer cupo, Establecimiento establecimiento) {
        if (cupo != null && cupo > establecimiento.getAforoMaximo()) {
            logger.warn("El cupo {} es mayor que el aforo del establecimiento con ID {}.", cupo, establecimiento.getId());
            throw new InvalidDataException("tipoEntrada", "cupo", cupo);
        }
    }

    /**
     * Comprueba que el establecimiento pertenezca al usuario que ha iniciado sesión.
     * Si no es suyo, Spring Security responde con un error 403.
     *
     * @param establecimiento establecimiento al que pertenece el tipo de entrada
     * @param email           email del usuario que ha iniciado sesión
     * @throws AccessDeniedException si el establecimiento es de otro usuario
     */
    private void checkOwner(Establecimiento establecimiento, String email) {
        if (!establecimiento.getUser().getEmail().equalsIgnoreCase(email)) {
            logger.warn("El usuario {} ha intentado acceder al establecimiento con ID {}, que no es suyo.",
                    email, establecimiento.getId());
            throw new AccessDeniedException("El establecimiento no pertenece al usuario");
        }
    }
}
