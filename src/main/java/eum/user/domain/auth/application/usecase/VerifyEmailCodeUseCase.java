package eum.user.domain.auth.application.usecase;

import eum.user.domain.auth.application.repository.VerificationCodeRepository;
import eum.user.global.exception.EmailVerificationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VerifyEmailCodeUseCase {

    private final VerificationCodeRepository verificationCodeRepository;

    public void verify(String email, String code) {
        String savedCode = verificationCodeRepository.getCode(email);

        if (savedCode == null) {
            throw new EmailVerificationException("인증 코드가 만료되었거나 존재하지 않습니다. 다시 요청해주세요.");
        }

        if (!savedCode.equals(code)) {
            throw new EmailVerificationException("인증 코드가 일치하지 않습니다.");
        }

        // 코드 검증 성공 → 코드 삭제 후 인증 완료 상태 저장 (10분 유효)
        verificationCodeRepository.deleteCode(email);
        verificationCodeRepository.markVerified(email);
    }
}
