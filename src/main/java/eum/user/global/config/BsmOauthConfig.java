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

    @Bean("bsmOauth")
    public BsmOauth bsmOauth() {
        return new BsmOauth(clientId, clientSecret);
    }
}
