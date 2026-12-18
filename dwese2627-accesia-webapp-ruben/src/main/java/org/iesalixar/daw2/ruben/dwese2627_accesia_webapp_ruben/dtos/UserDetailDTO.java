package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO de detalle de User.
 * Pensado para vistas de detalle donde, en un futuro,
 * se puedan incluir colecciones relacionadas (roles, establecimientos, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailDTO {

    private Long id;

    private String email;

    private Boolean active;

    private Boolean accountNonLocked;

    private LocalDateTime lastPasswordChange;

    private LocalDateTime passwordExpiresAt;

    private Integer failedLoginAttempts;

    private Boolean emailVerified;

    private Boolean mustChangePassword;

    // ────────────────────────────────────────────
    // Campos del perfil del usuario (UserProfile)
    // ────────────────────────────────────────────

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String profileImage;

    private String bio;

    private String locale;

    // ────────────────────────────────────────────
    // Roles del usuario (nombres de rol)
    // ────────────────────────────────────────────
    private Set<String> roles;
}
