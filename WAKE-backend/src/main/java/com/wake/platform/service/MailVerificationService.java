package com.wake.platform.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.wake.platform.common.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class MailVerificationService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;
    private final Cache<String, String> verificationCodeCache;

    @Value("${wake.mail.from:${spring.mail.username}}")
    private String from;

    public void sendPasswordResetCode(String email) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        verificationCodeCache.put(cacheKey(email), code);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("WAKE 平台密码重置验证码");
        message.setText("您的密码重置验证码是：" + code + "。验证码 10 分钟内有效。");
        mailSender.send(message);
    }

    public void verify(String email, String code) {
        String cached = verificationCodeCache.getIfPresent(cacheKey(email));
        if (cached == null || !cached.equals(code)) {
            throw BizException.badRequest("验证码错误或已过期");
        }
        verificationCodeCache.invalidate(cacheKey(email));
    }

    private String cacheKey(String email) {
        return "password-reset:" + email.toLowerCase();
    }
}
