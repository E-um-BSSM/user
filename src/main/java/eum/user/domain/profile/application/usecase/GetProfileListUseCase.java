package eum.user.domain.profile.application.usecase;

import eum.user.domain.profile.application.exception.UserNotFoundException;
import eum.user.domain.profile.entity.User;
import eum.user.domain.profile.application.repository.UserRepository;
import eum.user.domain.profile.application.dto.response.ProfileListResponse;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.domain.profile.application.repository.ProfileRepository;
import eum.user.domain.profile.entity.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetProfileListUseCase {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ProfileListResponse getProfileList() {
        List<Profile> profiles = profileRepository.findAll();
        List<ProfileResponse> profileList = profiles.stream().map(profile -> {
            String username = userRepository.findByUserId(profile.getUserId()).map(User::getUsername)
                    .orElseThrow(UserNotFoundException::new);
            return ProfileResponse.from(username, profile);
        }).toList();

        ProfileListResponse profileListResponse = new ProfileListResponse(profileList);
        return profileListResponse;
    }
}
