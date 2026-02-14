package eum.user.domain.profile.application.usecase;

import eum.user.domain.profile.application.exception.ProfileNotFoundException;
import eum.user.domain.profile.application.exception.UserNotFoundException;
import eum.user.domain.profile.entity.User;
import eum.user.domain.profile.application.repository.UserRepository;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.domain.profile.application.repository.ProfileRepository;
import eum.user.domain.profile.entity.Profile;
import eum.user.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetProfileUseCase {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        Profile profile = profileRepository.findById(user.getUserId())
                .orElseThrow(ProfileNotFoundException::new);
        return ProfileResponse.from(username,  profile);
    }
}
