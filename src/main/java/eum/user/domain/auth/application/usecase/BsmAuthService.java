package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.BsmUserSyncRequest;
import eum.user.domain.auth.application.dto.response.SignInResponse;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.global.config.JwtProperties;
import eum.user.global.constclass.SystemRole;
import eum.user.global.exception.BadRequestException;
import eum.user.global.util.JwtUtil;
import leehj050211.bsmOauth.BsmOauth;
import leehj050211.bsmOauth.dto.resource.BsmUserResource;
import leehj050211.bsmOauth.exception.BsmOAuthCodeNotFoundException;
import leehj050211.bsmOauth.exception.BsmOAuthInvalidClientException;
import leehj050211.bsmOauth.exception.BsmOAuthTokenNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BsmAuthService {

    private final BsmOauth bsmOauth;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenRepository tokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public SignInResponse bsmLogin(String authCode) {
        try {
            String token = bsmOauth.getToken(authCode);
            BsmUserResource resource = bsmOauth.getResource(token);

            String bsmId = String.valueOf(resource.getUserCode());
            String email = resource.getEmail();
            String nickname = resource.getNickname();

            return syncBsmUser(new BsmUserSyncRequest(bsmId, email, nickname));

        } catch (BsmOAuthCodeNotFoundException e) {
            throw new BadRequestException("BSM OAuth code not found");
        } catch (BsmOAuthTokenNotFoundException e) {
            throw new BadRequestException("BSM OAuth token not found");
        } catch (BsmOAuthInvalidClientException e) {
            throw new BadRequestException("BSM OAuth invalid client configuration");
        } catch (IOException e) {
            throw new RuntimeException("BSM OAuth IO error", e);
        }
    }
}
