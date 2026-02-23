package eum.user.domain.profile.application.usecase;

import eum.user.domain.auth.application.repository.UserRepository;
import eum.user.domain.profile.application.dto.request.ProfileRequest;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.domain.profile.application.repository.ProfileRepository;
import eum.user.domain.profile.entity.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProfileUseCase {

    private final ProfileRepository profileRepository;

    @Transactional
    public void createProfile(String currentUserId) {
        if (profileRepository.existsById(currentUserId)) {
            return;
        }

        Profile profile = Profile.builder()
                .userId(currentUserId)
                .imgUrl("basic")
                .build();

        profileRepository.save(profile);
    }
}
