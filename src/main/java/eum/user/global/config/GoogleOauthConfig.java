package eum.user.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleOauthConfig {

    @Value("${google.auth.client-id}")
    private String clientId;

    @Value("${google.auth.client-secret}")
    private String clientSecret;

    @Value("${google.auth.redirect-uri}")
    private String redirectUri;

    @Value("${google.auth.frontend-callback-url}")
    private String frontendCallbackUrl;

    @Value("${google.auth.state-cookie-domain:}")
    private String stateCookieDomain;

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public String getFrontendCallbackUrl() {
        return frontendCallbackUrl;
    }

    public String getStateCookieDomain() {
        return stateCookieDomain;
    }
}
