package eum.user.domain.past.service;

import eum.user.domain.profile.application.dto.request.ProfileRequest;
import eum.user.domain.profile.application.dto.response.ProfileListResponse;
import eum.user.domain.profile.application.dto.response.ProfileResponse;
import eum.user.domain.profile.entity.Profile;
import eum.user.domain.profile.entity.User;
import eum.user.domain.profile.application.repository.ProfileRepository;
import eum.user.domain.profile.application.repository.UserRepository;
import eum.user.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Profile profile = profileRepository.findById(user.getUserId())
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return ProfileResponse.from(username,  profile);
    }

    @Transactional
    public void updateProfile(String currentUserId, ProfileRequest request) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Profile profile = profileRepository.findById(currentUserId)
                .orElseGet(() -> profileRepository.save(request.toEntity(currentUserId)));

        profile.update(request.imgUrl());
    }

    @Transactional(readOnly = true)
    public ProfileListResponse getProfileList() {
        List<Profile> profiles = profileRepository.findAll();
        List<ProfileResponse> profileList = profiles.stream().map(profile -> {
            String username = userRepository.findByUserId(profile.getUserId()).map(User::getUsername)
                    .orElse("Unknown");
            return ProfileResponse.from(username, profile);
        }).toList();

        ProfileListResponse profileListResponse = new ProfileListResponse(profileList);
        return profileListResponse;
    }
}
