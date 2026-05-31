package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.SignUpRequest;
import eum.user.domain.auth.application.dto.response.SignUpResponse;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.application.repository.VerificationCodeRepository;
import eum.user.domain.auth.entity.User;
import eum.user.domain.profile.application.usecase.CreateProfileUseCase;
import eum.user.global.exception.EmailAlreadyExistException;
import eum.user.global.exception.EmailNotVerifiedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignUpUseCase {

    private final UserRepository userRepository;
    private final CreateProfileUseCase createProfileUseCase;
    private final VerificationCodeRepository verificationCodeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        if (!verificationCodeRepository.isVerified(request.email())) {
            throw new EmailNotVerifiedException("이메일 인증을 먼저 완료해주세요: " + request.email());
        }

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailAlreadyExistException("Already Exist by this email: " + request.email());
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User user = request.toEntity(encodedPassword);
        user = userRepository.save(user);

        createProfileUseCase.createProfile(user.getId());

        verificationCodeRepository.deleteVerified(request.email());

        return SignUpResponse.from(user);
    }
}
