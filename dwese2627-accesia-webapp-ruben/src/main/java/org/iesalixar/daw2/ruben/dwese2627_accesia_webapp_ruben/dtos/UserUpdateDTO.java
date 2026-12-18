package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO reutilizable para actualizar usuarios.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @NotNull(message = "{msg.user.id.notnull}")
    private Long id;

    @Email(message = "{msg.user.email.invalid}")
    @NotBlank(message = "{msg.user.email.notblank}")
    @Size(min = 4, max = 100, message = "{msg.user.email.size}")
    private String email;

    @NotNull(message = "{msg.user.active.notnull}")
    private Boolean active;

    @NotNull(message = "{msg.user.accountNonLocked.notnull}")
    private Boolean accountNonLocked;

    @PastOrPresent(message = "{msg.user.lastPasswordChange.pastorpresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime lastPasswordChange;

    @FutureOrPresent(message = "{msg.user.passwordExpiresAt.futureorpresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime passwordExpiresAt;

    @Min(value = 0, message = "{msg.user.failedLoginAttempts.min}")
    private Integer failedLoginAttempts;

    @NotNull(message = "{msg.user.emailVerified.notnull}")
    private Boolean emailVerified;

    @NotNull(message = "{msg.user.mustChangePassword.notnull}")
    private Boolean mustChangePassword;

    // ─────────────────────────────────────
    // Roles seleccionados (ids de Role) - OBLIGATORIOS
    // ─────────────────────────────────────
    @NotEmpty(message = "{msg.user.roles.notempty}")
    private Set<Long> roleIds = new HashSet<>();
}
