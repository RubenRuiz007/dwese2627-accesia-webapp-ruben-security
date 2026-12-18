package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services;

import java.util.Map;

public interface AppUrlService {
    String buildResetUrl(String rawToken);

    String buildUrl(String path, Map<String, String> queryParams);
}
