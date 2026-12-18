package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.UserProfile;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserProfileRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidFileException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers.UserProfileMapper;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserProfileFormDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * Implementación de UserProfileService.
 *
 * Aquí vive la lógica de negocio del perfil:
 * búsqueda de usuario/perfil, reglas de validación de imagen y persistencia.
 */
@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

    /**
     * Límite de tamaño máximo permitido para la imagen (2MB).
     */
    private static final long MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Construye el DTO del formulario de perfil para un usuario identificado por email.
     *
     * Caso de uso típico: página "Mi perfil" donde el usuario se identifica por email
     * (en tu ejemplo, un email fijo). El método:
     *
     * - busca el User por email,
     * - busca su UserProfile (puede no existir),
     * - mapea User + UserProfile → UserProfileFormDTO.
     *
     * @param email email del usuario a cargar.
     * @return DTO con los datos del formulario (si no existe perfil, campos vacíos).
     * @throws ResourceNotFoundException
     *         si no existe el usuario con ese email.
     */
    @Override
    public UserProfileFormDTO getFormByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));

        Optional<UserProfile> profileOpt = userProfileRepository.findById(user.getId());
        UserProfile profile = profileOpt.orElse(null);

        return UserProfileMapper.toFormDto(user, profile);
    }

    /**
     * Actualiza o crea el perfil de usuario a partir del DTO del formulario.
     *
     * Aplica la lógica:
     *
     * - comprueba que el User existe,
     * - carga el UserProfile si existe,
     * - si se adjunta imagen: valida tipo/tamaño, guarda nueva y borra anterior,
     * - crea o actualiza la entidad perfil y persiste con Spring Data.
     *
     * @param email            email del usuario conectado (sacado del Principal).
     * @param profileDto       datos del formulario.
     * @param profileImageFile imagen subida (puede ser null o vacía).
     * @throws ResourceNotFoundException
     *         si no existe el usuario con ese email.
     * @throws InvalidFileException
     *         si la imagen no cumple validaciones (tipo/tamaño) o no se puede guardar.
     */
    @Override
    public void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile) {
        logger.info("Actualizando perfil para email={}", email);

        // 1) Buscar User por email (fuente de verdad)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));

        Long userId = user.getId();

        // 2) Cargar perfil (puede no existir)
        UserProfile profile = userProfileRepository.findById(userId).orElse(null);
        boolean isNew = (profile == null);

        // 3) La ruta de la imagen actual se coge de la entidad, nunca del formulario (puede ser null)
        String oldImagePath = isNew ? null : profile.getProfileImage();
        profileDto.setProfileImage(oldImagePath);
        boolean hayImagenNueva = profileImageFile != null && !profileImageFile.isEmpty();

        // Si hay imagen nueva, validar + guardar
        if (hayImagenNueva) {

            // Validaciones semánticas (lanzan InvalidFileException)
            validateProfileImage(profileImageFile);

            String newImageWebPath = fileStorageService.saveFile(profileImageFile);
            if (newImageWebPath == null || newImageWebPath.isBlank()) {
                // Se lanza la excepción (resource, field, value, detail)
                throw new InvalidFileException(
                        "userProfile",
                        "profileImageFile",
                        profileImageFile.getOriginalFilename(),
                        "No se pudo guardar la imagen de perfil."
                );
            }

            profileDto.setProfileImage(newImageWebPath);
        }

        // 4) Crear o actualizar entidad de perfil
        if (isNew) {
            profile = UserProfileMapper.toNewEntity(profileDto, user);
        } else {
            UserProfileMapper.copyToExistingEntity(profileDto, profile);
        }

        // 5) Persistir
        userProfileRepository.save(profile);

        // 6) Borrar la imagen anterior si se ha cambiado por otra
        if (hayImagenNueva && oldImagePath != null && !oldImagePath.isBlank()) {
            fileStorageService.deleteFile(oldImagePath);
        }
    }

    /**
     * Valida la imagen del perfil:
     *
     * - tipo MIME debe empezar por image/
     * - tamaño máximo 2MB
     *
     * @param file fichero subido
     * @throws InvalidFileException
     *         si no cumple validaciones.
     */
    private void validateProfileImage(MultipartFile file) {
        String contentType = file.getContentType();
        // MIME inválido
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFileException(
                    "userProfile",
                    "profileImageFile",
                    contentType,
                    "Tipo de archivo no permitido"
            );
        }
        // Tamaño excedido
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidFileException(
                    "userProfile",
                    "profileImageFile",
                    file.getSize(),
                    "Archivo demasiado grande (máximo " + MAX_IMAGE_SIZE_BYTES + " bytes)"
            );
        }
    }
}
