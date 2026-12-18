package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

public interface PasswordResetService {
    void requestPasswordReset(String email, String requestIp, String userAgent);

    void resetPassword(String rawToken, String newPassword);
}
