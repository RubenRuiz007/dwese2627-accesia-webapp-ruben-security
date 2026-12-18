package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.repositories.UserRepository;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Se ejecuta cuando un usuario inicia sesión bien en GitHub o en Google.
 * Comprueba que ese usuario esté registrado en la base de datos de la aplicación.
 * Si no lo está, se lanza una excepción que recoge CustomOAuth2FailureHandler.
 * Si lo está, se cargan sus roles y se le envía a la página de inicio.
 */
@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    /**
     * Maneja el evento de autenticación exitosa con OAuth2.
     * Verifica si el usuario autenticado ya existe en la base de datos de la aplicación.
     * Si no existe, se lanza una excepción. Si existe, se redirige al inicio.
     *
     * @param request        Objeto HttpServletRequest que contiene la solicitud HTTP.
     * @param response       Objeto HttpServletResponse que contiene la respuesta HTTP.
     * @param authentication Objeto Authentication que representa al usuario autenticado.
     * @throws IOException      Si ocurre un error en la redirección.
     * @throws ServletException Si ocurre un error en el manejo de la solicitud.
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // Obtener el objeto OAuth2User del usuario autenticado
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // Saber con qué proveedor ha entrado: "github" o "google"
        String provider = ((OAuth2AuthenticationToken) authentication).getAuthorizedClientRegistrationId();

        // Google identifica al usuario por su email y GitHub por su nombre de usuario (login)
        String username = "google".equals(provider)
                ? oAuth2User.getAttribute("email")
                : oAuth2User.getAttribute("login");

        // Verificar si el usuario está registrado en la base de datos
        if (!userRepository.existsByEmail(username)) {
            // Lanzar una excepción estándar de Spring Security. Esto hará que se gestione por el handler CustomOAuth2FailureHandler
            throw new OAuth2AuthenticationException("El usuario " + username + " no está registrado en el sistema.");
        }

        // Cargar los detalles del usuario desde la base de datos
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

        // Un usuario inactivo o bloqueado tampoco puede entrar con GitHub o Google
        if (!userDetails.isEnabled() || !userDetails.isAccountNonLocked()) {
            throw new OAuth2AuthenticationException("El usuario " + username + " está desactivado o bloqueado.");
        }

        // Crear un nuevo objeto Authentication con los detalles del usuario cargados
        // userDetails.getAuthorities() contiene los detalles de los roles y permisos que se han establecido en el customUserDetailsService.loadUserByUsername
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );

        // Establecer el nuevo objeto Authentication en el SecurityContextHolder
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // Si el usuario está registrado, redirigir a la página principal
        response.sendRedirect("/");
    }
}
