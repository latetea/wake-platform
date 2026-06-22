package com.wake.platform.config;

import com.wake.platform.entity.User;
import com.wake.platform.enums.UserRole;
import com.wake.platform.enums.UserStatus;
import com.wake.platform.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@ConditionalOnProperty(value = "wake.admin.init-enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${wake.admin.username}")
    private String username;

    @Value("${wake.admin.password}")
    private String password;

    @Value("${wake.admin.email}")
    private String email;

    @Override
    public void run(String... args) {
        if (!StringUtils.hasText(username) || userMapper.findByUsername(username) != null) {
            return;
        }
        User admin = new User();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setEmail(email);
        admin.setPhone("");
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ENABLED);
        userMapper.insert(admin);
    }
}
