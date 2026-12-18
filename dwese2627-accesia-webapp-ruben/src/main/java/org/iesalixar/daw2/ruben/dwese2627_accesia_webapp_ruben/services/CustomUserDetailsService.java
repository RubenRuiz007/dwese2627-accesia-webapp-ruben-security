package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.User;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Servicio de Spring Security que carga un usuario de la base de datos a partir de lo que
 * se escribe en el login. En este proyecto el "username" es el email del usuario.
 * No deja entrar a los usuarios inactivos ni a los bloqueados.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private UserRepository userRepository;

    /**
     * Carga los detalles de autenticación/autorización del usuario a partir del "username".
     *
     * En este proyecto username == email, por lo que se consulta
     * UserRepository#findByEmail(String).
     *
     * Devuelve un UserDetails con:
     *
     * - username: email
     * - password: hash BCrypt almacenado en password_hash
     * - authorities: roles tipo ROLE_USER, ROLE_ADMIN, etc.
     * - disabled: basado en active
     *
     * @param username email introducido en el formulario de login.
     * @return UserDetails que Spring Security usará para autenticar y autorizar.
     * @throws UsernameNotFoundException si no existe un usuario con ese email.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Log de entrada (sin datos sensibles; el email es aceptable en muchos entornos,
        // aunque en producción a veces se enmascara).
        log.debug("Entrando en loadUserByUsername(username={})", username);

        final String email = username;

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("No se encontró usuario con email={}", email);
                    return new UsernameNotFoundException("Usuario no encontrado: " + email);
                });

        // Construimos el UserDetails de Spring Security.
        // OJO: nunca loguear contraseñas ni hashes.
        // Se necesita el org.springframework.security.core.userdetails para poder diferenciarlo de nuestro User
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(
                        user.getRoles().stream()
                                .map(role -> role.getName()) // ROLE_ADMIN, ROLE_USER...
                                .collect(Collectors.toList())
                                .toArray(new String[0])
                )
                .accountExpired(false)
                .accountLocked(!user.getAccountNonLocked())
                .credentialsExpired(false)
                .disabled(!user.getActive())
                .build();

        // Log de salida
        log.debug("Saliendo de loadUserByUsername(email={}) -> authorities={}",
                user.getEmail(),
                userDetails.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .collect(Collectors.toList())
        );

        return userDetails;
    }
}
