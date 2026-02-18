package eum.user.global.exception;

public class TokenNotFoundException extends SecurityException {
    public TokenNotFoundException(String message) {
        super(message);
    }
}
