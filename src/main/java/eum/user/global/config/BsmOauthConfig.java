package eum.user.global.config;

import leehj050211.bsmOauth.BsmOauth;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BsmOauthConfig {

    private final String BSM_AUTH_CLIENT_ID = "8ed791a5";
    private final String BSM_AUTH_CLIENT_SECRET = "c09e296273383f5f1c0d735d6d52f966";

    @Bean("bsmOauth")
    public BsmOauth bsmOauth() {
        return new BsmOauth(BSM_AUTH_CLIENT_ID, BSM_AUTH_CLIENT_SECRET);
    }
}
