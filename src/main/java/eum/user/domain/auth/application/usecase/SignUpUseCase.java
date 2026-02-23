package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.dto.request.SignUpRequest;
import eum.user.domain.auth.application.dto.response.SignUpResponse;
import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.auth.entity.User;
import eum.user.domain.profile.application.usecase.CreateProfileUseCase;
import eum.user.domain.profile.application.usecase.UpdateProfileUseCase;
import eum.user.global.exception.EmailAlreadyExistException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignUpUseCase {

    private final UserRepository userRepository;
    private final CreateProfileUseCase createProfileUseCase;

    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailAlreadyExistException("Already Exist by this email: " + request.email());
        }
        User user = request.toEntity();

        user = userRepository.save(user);

        createProfileUseCase.createProfile(user.getId());

        return SignUpResponse.from(user);
    }
}
