package eum.user.global.config;

import leehj050211.bsmOauth.BsmOauth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BsmOauthConfig {

    @Value("${bsm.auth.client-id}")
    private String clientId;

    @Value("${bsm.auth.client-secret}")
    private String clientSecret;

    @Value("${bsm.auth.redirect-uri}")
    private String redirectUri;

    @Value("${bsm.auth.frontend-callback-url}")
    private String frontendCallbackUrl;

    @Value("${bsm.auth.state-cookie-domain:}")
    private String stateCookieDomain;

    public String getClientId() {
        return clientId;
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

    @Bean("bsmOauth")
    public BsmOauth bsmOauth() {
        return new BsmOauth(clientId, clientSecret);
    }
}
