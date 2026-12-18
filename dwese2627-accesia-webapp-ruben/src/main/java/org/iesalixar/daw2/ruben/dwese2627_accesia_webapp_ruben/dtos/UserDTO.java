package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO genérico de lectura para User.
 * Se puede usar tanto para listados como para vistas de detalle simples.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    private String email;

    private Boolean active;

    private Boolean accountNonLocked;

    private LocalDateTime lastPasswordChange;

    private LocalDateTime passwordExpiresAt;

    private Integer failedLoginAttempts;

    private Boolean emailVerified;

    private Boolean mustChangePassword;

    // Roles asociados al usuario (nombres técnicos: ROLE_ADMIN, ROLE_USER, etc.)
    private Set<String> roles;
}
