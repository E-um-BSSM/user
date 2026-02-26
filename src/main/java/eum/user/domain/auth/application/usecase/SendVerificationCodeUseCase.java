package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.repository.VerificationCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class SendVerificationCodeUseCase {

    private final JavaMailSender mailSender;
    private final VerificationCodeRepository verificationCodeRepository;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_LENGTH = 6;

    public void sendCode(String email) {
        String code = generateCode();

        verificationCodeRepository.saveCode(email, code);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("[E-um] 이메일 인증 코드");
        message.setText(
                "안녕하세요! E-um입니다.\n\n" +
                        "이메일 인증 코드: " + code + "\n\n" +
                        "이 코드는 5분 동안 유효합니다.\n" +
                        "본인이 요청하지 않은 경우 이 이메일을 무시하세요.");

        mailSender.send(message);
    }

    private String generateCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(RANDOM.nextInt(10));
        }
        return code.toString();
    }
}
