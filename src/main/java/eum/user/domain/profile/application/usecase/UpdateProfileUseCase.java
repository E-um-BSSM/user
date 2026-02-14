package eum.user.domain.profile.application.usecase;

import eum.user.domain.profile.application.exception.UserNotFoundException;
import eum.user.domain.profile.entity.User;
import eum.user.domain.profile.application.repository.UserRepository;
import eum.user.domain.profile.application.dto.request.ProfileRequest;
import eum.user.domain.profile.application.repository.ProfileRepository;
import eum.user.domain.profile.entity.Profile;
import eum.user.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateProfileUseCase {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional
    public void updateProfile(String currentUserId, ProfileRequest request) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(UserNotFoundException::new);

        Profile profile = profileRepository.findById(currentUserId)
                .orElseGet(() -> profileRepository.save(request.toEntity(currentUserId)));

        profile.update(request.imgUrl());
    }
}
