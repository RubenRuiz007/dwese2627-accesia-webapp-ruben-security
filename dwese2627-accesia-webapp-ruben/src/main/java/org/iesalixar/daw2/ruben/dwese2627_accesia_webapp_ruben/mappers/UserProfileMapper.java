package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.mappers;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.UserProfile;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.UserProfileFormDTO;

/**
 * Mapper utilitario entre la entidad UserProfile y su DTO de formulario
 * UserProfileFormDTO.
 *
 * Está pensado para la funcionalidad "Mi perfil", donde el mismo formulario
 * se usa tanto para crear el perfil (si no existe) como para editarlo.
 *
 * Implementación simple sin frameworks de mapeo.
 */
public class UserProfileMapper {

    // ─────────────────────────────────────────
    // Entity → DTO (formulario perfil)
    // ─────────────────────────────────────────

    /**
     * Convierte una combinación de User + UserProfile en un
     * UserProfileFormDTO.
     *
     * Si el perfil es null, se devuelve un DTO con datos básicos del User
     * (id, email) y el resto de campos vacíos, útil para mostrar el formulario
     * de creación.
     *
     * @param user    Usuario autenticado (obligatorio).
     * @param profile Perfil del usuario (puede ser null).
     * @return DTO para el formulario de perfil.
     */
    public static UserProfileFormDTO toFormDto(User user, UserProfile profile) {
        if (user == null) {
            return null;
        }

        UserProfileFormDTO dto = new UserProfileFormDTO();
        dto.setUserId(user.getId());
        dto.setEmail(user.getEmail());

        if (profile != null) {
            dto.setFirstName(profile.getFirstName());
            dto.setLastName(profile.getLastName());
            dto.setPhoneNumber(profile.getPhoneNumber());
            dto.setProfileImage(profile.getProfileImage());
            dto.setBio(profile.getBio());
            dto.setLocale(profile.getLocale());
        }

        return dto;
    }

    // ─────────────────────────────────────────
    // DTO (form) → Entity (create/update)
    // ─────────────────────────────────────────

    /**
     * Crea una nueva entidad UserProfile a partir de un
     * UserProfileFormDTO y un User.
     *
     * Pensado para el caso en el que el perfil aún no existe en base de datos.
     * El id se toma del User asociado mediante la anotación @MapsId.
     *
     * @param dto  DTO del formulario.
     * @param user Entidad User asociada (obligatoria).
     * @return Nueva entidad UserProfile sin persistir.
     */
    public static UserProfile toNewEntity(UserProfileFormDTO dto, User user) {
        if (dto == null || user == null) {
            return null;
        }

        UserProfile profile = new UserProfile();
        // Relación 1:1 con shared primary key
        profile.setUser(user);
        // No se pone el id: lo coge Hibernate del usuario gracias a @MapsId

        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setProfileImage(dto.getProfileImage());
        profile.setBio(dto.getBio());
        profile.setLocale(dto.getLocale());

        return profile;
    }

    /**
     * Copia los campos editables de UserProfileFormDTO sobre una
     * entidad UserProfile existente.
     *
     * Recomendado para el caso de edición, manteniendo el estado de persistencia
     * y las propiedades gestionadas por la BD (created_at, updated_at, etc.).
     *
     * @param dto     DTO con los datos del formulario.
     * @param profile Entidad UserProfile existente (ya cargada de BD).
     */
    public static void copyToExistingEntity(UserProfileFormDTO dto, UserProfile profile) {
        if (dto == null || profile == null) {
            return;
        }

        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setProfileImage(dto.getProfileImage());
        profile.setBio(dto.getBio());
        profile.setLocale(dto.getLocale());
        // No tocar profile.setId(...)
        // Ni profile.setUser(...) salvo que cambies la relación (no es el caso)
    }
}
