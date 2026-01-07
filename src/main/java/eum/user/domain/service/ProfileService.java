package eum.user.domain.service;

import eum.user.domain.dto.reponse.ProfileResponse;
import eum.user.domain.dto.request.ProfileRequest;
import eum.user.domain.entity.Profile;
import eum.user.domain.entity.User;
import eum.user.domain.repository.ProfileRepository;
import eum.user.domain.repository.UserRepository;
import eum.user.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;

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
        return toResponse(user.getUsername(), profile);
    }

    @Transactional
    public ProfileResponse updateProfile(String currentUserId, ProfileRequest request) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Profile profile = profileRepository.findById(currentUserId)
                .orElse(Profile.builder()
                        .userId(user.getUserId())
                        .imgUrl(request.imgUrl())
                        .build());

        profile.update(request.imgUrl());
        Profile saved = profileRepository.save(profile);
        return toResponse(user.getUsername(), saved);
    }

    @Transactional(readOnly = true)
    public Page<ProfileResponse> listProfiles(Pageable pageable) {
        Page<Profile> profiles = profileRepository.findAll(pageable);
        Map<String, User> usersById = userRepository.findAllById(
                profiles.stream().map(Profile::getUserId).toList()
        ).stream().collect(Collectors.toMap(User::getUserId, user -> user));
        return profiles.map(profile -> {
            User user = usersById.get(profile.getUserId());
            if (user == null) {
                throw new NotFoundException("User not found");
            }
            return toResponse(user.getUsername(), profile);
        });
    }

    private ProfileResponse toResponse(String username, Profile profile) {
        return new ProfileResponse(
                username,
                profile.getImgUrl(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
