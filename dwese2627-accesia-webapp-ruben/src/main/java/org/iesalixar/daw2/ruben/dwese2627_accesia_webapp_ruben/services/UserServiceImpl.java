package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import jakarta.transaction.Transactional;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.Role;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceInUseException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.EstablecimientoRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.RoleRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserUpdateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

/**
 * Implementación del servicio de Users.
 *
 * Centraliza la lógica de negocio y los casos de uso relacionados con User:
 *
 * - Listado paginado.
 * - Alta / edición / borrado.
 * - Detalle del usuario con sus roles asociados.
 * - Regla de negocio: el email del usuario debe ser único.
 * - Asignación de roles a los usuarios.
 * - Aplicación de la política de caducidad de contraseñas.
 *
 * Además, encapsula el acceso a datos mediante UserRepository y RoleRepository,
 * y transforma Entities ↔ DTOs usando UserMapper.
 *
 * Este diseño facilita que el Controller MVC se limite a:
 *
 * - Validar formularios.
 * - Gestionar Model/RedirectAttributes.
 * - Traducir excepciones semánticas a mensajes (o a HTTP en REST).
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    // Política de caducidad de contraseña expresada en días.
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EstablecimientoRepository establecimientoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    /**
     * Devuelve un listado paginado de usuarios.
     *
     * @param pageable paginación y ordenación
     * @return página de UserDTO
     */
    @Override
    public Page<UserDTO> list(Pageable pageable) {
        logger.info("Listando usuarios con paginación: {}", pageable);

        Page<UserDTO> users = userRepository.findAll(pageable).map(UserMapper::toDTO);

        logger.info("Se han obtenido {} usuarios de un total de {}.",
                users.getNumberOfElements(), users.getTotalElements());

        return users;
    }


    /**
     * Devuelve la lista de roles disponibles para un select.
     *
     * Se usa en formularios de alta/edición, y también para recargar
     * el formulario cuando hay errores de validación.
     *
     * @return lista de roles
     */
    @Override
    public List<Role> listAllRoles() {
        logger.info("Listando todos los roles para el desplegable.");

        List<Role> roles = roleRepository.findAll();

        logger.info("Se han obtenido {} roles.", roles.size());

        return roles;
    }


    /**
     * Obtiene los datos necesarios para editar un usuario.
     *
     * @param id id del usuario
     * @return DTO de edición
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Override
    public UserUpdateDTO getForEdit(Long id) {
        logger.info("Obteniendo el usuario con ID {} para editar.", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el usuario con ID {}", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toUpdateDTO(user);
    }


    /**
     * Crea un nuevo usuario.
     *
     * Reglas principales:
     *
     * - El email debe ser único.
     * - Se aplica la política de caducidad de contraseña.
     * - Se asignan los roles seleccionados en el formulario.
     *
     * @param dto datos del formulario
     * @throws DuplicateResourceException si el email ya existe
     */
    @Override
    public void create(UserCreateDTO dto) {
        logger.info("Creando un usuario nuevo.");

        if (userRepository.existsByEmail(dto.getEmail())) {
            logger.warn("No se puede crear el usuario: el email ya existe.");
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        // Aplicamos la política de caducidad de contraseña.
        applyPasswordExpiryPolicy(dto);

        // Recuperamos los roles seleccionados en el formulario.
        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Se han obtenido {} roles para el usuario nuevo.", roles.size());

        // Transformamos el DTO en una entidad incluyendo sus roles.
        User user = UserMapper.toEntity(dto, roles);
        // La contraseña se guarda cifrada, nunca como la escribe el administrador
        user.setPasswordHash(passwordEncoder.encode(dto.getPasswordHash()));

        userRepository.save(user);

        logger.info("Usuario creado con ID {}", user.getId());
    }


    /**
     * Actualiza un usuario existente.
     * Reglas aplicadas:
     *
     * - El email debe seguir siendo único (ignorando la propia entidad).
     * - El usuario debe existir.
     * - Se aplica la política de caducidad de contraseña.
     * - Se actualizan los roles seleccionados en el formulario.
     *
     * @param dto datos del formulario de edición
     * @throws DuplicateResourceException si el email ya lo usa otro usuario
     * @throws ResourceNotFoundException si no existe el usuario a actualizar
     */
    @Override
    public void update(UserUpdateDTO dto) {
        logger.info("Actualizando usuario con ID {}", dto.getId());

        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
            logger.warn("No se puede actualizar el usuario con ID {}: el email ya existe.", dto.getId());
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        User user = userRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("No se encontró el usuario con ID {}", dto.getId());
                    return new ResourceNotFoundException("user", "id", dto.getId());
                });

        // Aplicamos la política de caducidad de contraseña.
        applyPasswordExpiryPolicy(dto);

        // Recuperamos los roles seleccionados en el formulario.
        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Se han obtenido {} roles para el usuario con ID {}", roles.size(), dto.getId());

        // Actualizamos los datos de la entidad existente.
        UserMapper.copyToExistingEntity(dto, user, roles);

        userRepository.save(user);

        logger.info("Usuario con ID {} actualizado.", user.getId());
    }


    /**
     * Elimina un usuario por id.
     *
     * @param id id del usuario
     * @throws ResourceNotFoundException si no existe
     * @throws ResourceInUseException si el usuario tiene establecimientos
     */
    @Override
    public void delete(Long id) {
        logger.info("Eliminando el usuario con ID {}", id);

        if (userRepository.findById(id).isEmpty()) {
            logger.warn("No se puede eliminar: no existe el usuario con ID {}", id);
            throw new ResourceNotFoundException("user", "id", id);
        }

        // Si tiene establecimientos no se borra
        if (establecimientoRepository.existsByUserId(id)) {
            logger.warn("No se puede eliminar: el usuario con ID {} tiene establecimientos.", id);
            throw new ResourceInUseException("user", "id", id);
        }

        userRepository.deleteById(id);

        logger.info("Usuario con ID {} eliminado.", id);
    }


    /**
     * Devuelve el detalle de un usuario con sus roles asociados.
     *
     * @param id id del usuario
     * @return DTO de detalle
     * @throws ResourceNotFoundException si no existe el usuario
     */
    @Override
    public UserDetailDTO getDetail(Long id) {
        logger.info("Obteniendo el detalle del usuario con ID {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("No se encontró el usuario con ID {}", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toDetailDTO(user);
    }


    /**
     * Aplica la política de caducidad de contraseña al DTO de creación.
     *
     * Reglas aplicadas:
     *
     * - Si lastPasswordChange es null, se establece a now().
     * - Se calcula passwordExpiresAt sumando PASSWORD_EXPIRY_DAYS.
     *
     * @param dto DTO de creación del usuario
     */
    private void applyPasswordExpiryPolicy(UserCreateDTO dto) {
        logger.debug("Calculando la caducidad de la contraseña del usuario nuevo.");

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }


    /**
     * Aplica la política de caducidad de contraseña al DTO de edición.
     *
     * @param dto DTO de edición del usuario
     */
    private void applyPasswordExpiryPolicy(UserUpdateDTO dto) {
        logger.debug("Calculando la caducidad de la contraseña del usuario con ID {}", dto.getId());

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }
}
