package eum.user.domain.profile.application.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super("User을 찾을 수 없습니다.");
    }
}
