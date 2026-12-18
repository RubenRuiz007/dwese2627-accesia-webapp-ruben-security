package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoUpdateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.Establecimiento;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidDataException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidFileException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceInUseException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers.EstablecimientoMapper;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.EstablecimientoRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implementación del servicio de Establecimiento.
 * Usa el repositorio para acceder a la base de datos y devuelve DTOs al controlador.
 * Desde un servicio se puede llamar a otros servicios: aquí se usa FileStorageService para las imágenes.
 */
@Service
@Transactional
public class EstablecimientoServiceImpl implements EstablecimientoService {

    private static final Logger logger = LoggerFactory.getLogger(EstablecimientoServiceImpl.class);

    /**
     * Límite de tamaño máximo permitido para la imagen (2 MB).
     */
    private static final long MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024;

    /**
     * Repositorio de establecimientos.
     */
    @Autowired
    private EstablecimientoRepository establecimientoRepository;

    /**
     * Repositorio de usuarios. Hace falta para asignar el dueño al crear un establecimiento.
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Servicio para guardar y borrar las imágenes de los establecimientos.
     */
    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Devuelve una página con los establecimientos del usuario.
     *
     * @param email    email del usuario que ha iniciado sesión
     * @param pageable número de página, tamaño y ordenación
     * @return página con los establecimientos
     */
    @Override
    @Transactional(readOnly = true)
    public Page<EstablecimientoDTO> list(String email, Pageable pageable) {
        logger.info("Listando los establecimientos de {} con paginación: {}", email, pageable);

        Page<EstablecimientoDTO> establecimientos = establecimientoRepository.findByUserEmail(email, pageable)
                .map(EstablecimientoMapper::toDTO);

        logger.info("Se han obtenido {} establecimientos de un total de {}.",
                establecimientos.getNumberOfElements(), establecimientos.getTotalElements());

        return establecimientos;
    }

    /**
     * Devuelve los datos de un establecimiento para rellenar el formulario de edición.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento
     * @return los datos del establecimiento
     * @throws ResourceNotFoundException si el establecimiento no existe
     * @throws AccessDeniedException si el establecimiento es de otro usuario (error 403)
     */
    @Override
    @Transactional(readOnly = true)
    public EstablecimientoUpdateDTO getForEdit(String email, Long id) {
        logger.info("Obteniendo el establecimiento con ID {} para editar.", id);

        Establecimiento establecimiento = establecimientoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el establecimiento con ID {}", id);
                    return new ResourceNotFoundException("establecimiento", "id", id);
                });

        // Solo el dueño puede editarlo
        checkOwner(establecimiento, email);

        return EstablecimientoMapper.toUpdateDTO(establecimiento);
    }

    /**
     * Crea un establecimiento nuevo comprobando que no exista otro con el mismo nombre en la misma dirección.
     * Si se adjunta una imagen, se valida (tipo y tamaño) y se guarda.
     *
     * @param email      email del usuario que ha iniciado sesión
     * @param dto        datos del formulario de alta
     * @param imagenFile imagen del establecimiento (opcional)
     * @throws DuplicateResourceException si ya existe un establecimiento con ese nombre y esa dirección
     * @throws InvalidFileException       si la imagen no es válida o no se puede guardar
     * @throws InvalidDataException       si el nombre no tiene ninguna letra
     */
    @Override
    public void create(String email, EstablecimientoCreateDTO dto, MultipartFile imagenFile) {
        logger.info("Creando establecimiento con nombre {}", dto.getNombre());

        // El nombre tiene que tener al menos una letra
        validateNombre(dto.getNombre());

        if (establecimientoRepository.existsByNombreAndDireccion(dto.getNombre().trim(), dto.getDireccion().trim())) {
            logger.warn("El establecimiento {} ya existe en {}.", dto.getNombre(), dto.getDireccion());
            throw new DuplicateResourceException("establecimiento", "nombre", dto.getNombre());
        }

        // La ruta de la imagen nunca se coge del formulario
        dto.setImagen(null);

        // Si hay imagen, validar + guardar
        if (imagenFile != null && !imagenFile.isEmpty()) {
            // Validaciones (lanzan InvalidFileException)
            validateImagen(imagenFile);

            String newImageWebPath = fileStorageService.saveFile(imagenFile);
            if (newImageWebPath == null || newImageWebPath.isBlank()) {
                throw new InvalidFileException(
                        "establecimiento",
                        "imagenFile",
                        imagenFile.getOriginalFilename(),
                        "No se pudo guardar la imagen."
                );
            }
            dto.setImagen(newImageWebPath);
        }

        Establecimiento establecimiento = EstablecimientoMapper.toEntity(dto);
        // El establecimiento se guarda a nombre del usuario que ha iniciado sesión
        establecimiento.setUser(findUser(email));
        establecimientoRepository.save(establecimiento);

        logger.info("Establecimiento creado con ID {}", establecimiento.getId());
    }

    /**
     * Actualiza un establecimiento comprobando que existe y que no hay otro con el mismo nombre en la misma dirección.
     * Si se adjunta una imagen nueva, se valida, se guarda y se borra la anterior.
     *
     * @param email      email del usuario que ha iniciado sesión
     * @param dto        datos del formulario de edición
     * @param imagenFile imagen nueva (opcional)
     * @throws DuplicateResourceException si otro establecimiento ya tiene ese nombre y esa dirección
     * @throws ResourceNotFoundException  si el establecimiento no existe
     * @throws InvalidFileException       si la imagen no es válida o no se puede guardar
     * @throws AccessDeniedException si el establecimiento es de otro usuario (error 403)
     * @throws InvalidDataException       si el nombre no tiene ninguna letra
     */
    @Override
    public void update(String email, EstablecimientoUpdateDTO dto, MultipartFile imagenFile) {
        logger.info("Actualizando establecimiento con ID {}", dto.getId());

        // El nombre tiene que tener al menos una letra
        validateNombre(dto.getNombre());

        Establecimiento establecimiento = establecimientoRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("No se encontró el establecimiento con ID {}", dto.getId());
                    return new ResourceNotFoundException("establecimiento", "id", dto.getId());
                });

        // Solo el dueño puede editarlo
        checkOwner(establecimiento, email);

        if (establecimientoRepository.existsByNombreAndDireccionAndIdNot(
                dto.getNombre().trim(), dto.getDireccion().trim(), dto.getId())) {
            logger.warn("El establecimiento {} ya existe en {}.", dto.getNombre(), dto.getDireccion());
            throw new DuplicateResourceException("establecimiento", "nombre", dto.getNombre());
        }

        // La ruta de la imagen actual se coge de la entidad, nunca del formulario (puede ser null)
        String oldImagePath = establecimiento.getImagen();
        dto.setImagen(oldImagePath);
        boolean hayImagenNueva = imagenFile != null && !imagenFile.isEmpty();

        // Si hay imagen nueva, validar + guardar
        if (hayImagenNueva) {
            // Validaciones (lanzan InvalidFileException)
            validateImagen(imagenFile);

            String newImageWebPath = fileStorageService.saveFile(imagenFile);
            if (newImageWebPath == null || newImageWebPath.isBlank()) {
                throw new InvalidFileException(
                        "establecimiento",
                        "imagenFile",
                        imagenFile.getOriginalFilename(),
                        "No se pudo guardar la imagen."
                );
            }
            dto.setImagen(newImageWebPath);
        }

        EstablecimientoMapper.copyToExistingEntity(dto, establecimiento);
        establecimientoRepository.save(establecimiento);

        // Borrar la imagen anterior si se ha cambiado por otra
        if (hayImagenNueva && oldImagePath != null && !oldImagePath.isBlank()) {
            fileStorageService.deleteFile(oldImagePath);
        }

        logger.info("Establecimiento con ID {} actualizado.", establecimiento.getId());
    }

    /**
     * Borra un establecimiento. No se deja borrar si todavía tiene tipos de entrada,
     * porque esos tipos de entrada se quedarían sin establecimiento.
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento que se quiere borrar
     * @throws ResourceNotFoundException si el establecimiento no existe
     * @throws ResourceInUseException    si el establecimiento todavía tiene tipos de entrada
     * @throws AccessDeniedException si el establecimiento es de otro usuario (error 403)
     */
    @Override
    public void delete(String email, Long id) {
        logger.info("Eliminando el establecimiento con ID {}", id);

        Establecimiento establecimiento = establecimientoRepository.findByIdWithTiposEntrada(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el establecimiento con ID {}", id);
                    return new ResourceNotFoundException("establecimiento", "id", id);
                });

        // Solo el dueño puede borrarlo
        checkOwner(establecimiento, email);

        // Si tiene tipos de entrada no se borra
        if (!establecimiento.getTiposEntrada().isEmpty()) {
            logger.warn("No se puede eliminar: el establecimiento con ID {} tiene {} tipos de entrada.",
                    id, establecimiento.getTiposEntrada().size());
            throw new ResourceInUseException("establecimiento", "id", id);
        }
        establecimientoRepository.deleteById(id);

        logger.info("Establecimiento con ID {} eliminado.", id);
    }

    /**
     * Devuelve el detalle de un establecimiento con sus tipos de entrada (los trae con JOIN FETCH).
     *
     * @param email email del usuario que ha iniciado sesión
     * @param id    id del establecimiento
     * @return el detalle del establecimiento
     * @throws ResourceNotFoundException si el establecimiento no existe
     * @throws AccessDeniedException si el establecimiento es de otro usuario (error 403)
     */
    @Override
    @Transactional(readOnly = true)
    public EstablecimientoDetailDTO getDetail(String email, Long id) {
        logger.info("Obteniendo el detalle del establecimiento con ID {}", id);

        Establecimiento establecimiento = establecimientoRepository.findByIdWithTiposEntrada(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el establecimiento con ID {}", id);
                    return new ResourceNotFoundException("establecimiento", "id", id);
                });

        // Solo el dueño puede verlo
        checkOwner(establecimiento, email);

        return EstablecimientoMapper.toDetailDTO(establecimiento);
    }

    /**
     * Valida la imagen del establecimiento:
     * - el tipo MIME tiene que empezar por image/
     * - el tamaño máximo es 2 MB
     *
     * @param file imagen subida
     * @throws InvalidFileException si no cumple las validaciones
     */
    private void validateImagen(MultipartFile file) {
        String contentType = file.getContentType();
        // Tipo no válido
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFileException(
                    "establecimiento",
                    "imagenFile",
                    contentType,
                    "Tipo de archivo no permitido"
            );
        }
        // Tamaño excedido
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidFileException(
                    "establecimiento",
                    "imagenFile",
                    file.getSize(),
                    "Archivo demasiado grande (máximo " + MAX_IMAGE_SIZE_BYTES + " bytes)"
            );
        }
    }

    /**
     * Comprueba que el nombre del establecimiento tenga al menos una letra
     * (no se permiten nombres como "123" o "---").
     *
     * @param nombre nombre escrito en el formulario
     * @throws InvalidDataException si el nombre no tiene ninguna letra
     */
    private void validateNombre(String nombre) {
        if (!nombre.matches(".*\\p{L}.*")) {
            logger.warn("El nombre de establecimiento {} no tiene ninguna letra.", nombre);
            throw new InvalidDataException("establecimiento", "nombre", nombre);
        }
    }

    /**
     * Comprueba que el establecimiento pertenezca al usuario que ha iniciado sesión.
     * Si no es suyo, Spring Security responde con un error 403.
     *
     * @param establecimiento establecimiento que se quiere ver, editar o borrar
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

    /**
     * Busca el usuario por su email y lanza una excepción si no existe.
     *
     * @param email email del usuario que ha iniciado sesión
     * @return el usuario encontrado
     * @throws ResourceNotFoundException si el usuario no existe
     */
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));
    }
}
