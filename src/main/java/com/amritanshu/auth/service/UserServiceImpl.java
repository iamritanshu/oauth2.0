package com.amritanshu.auth.service;

import com.amritanshu.auth.config.AuthProperties;
import com.amritanshu.auth.domain.AccountStatus;
import com.amritanshu.auth.domain.AppUser;
import com.amritanshu.auth.exception.InvalidGrantException;
import com.amritanshu.auth.exception.ResourceConflictException;
import com.amritanshu.auth.repository.AppUserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties authProperties;

    public UserServiceImpl(AppUserRepository userRepository, PasswordEncoder passwordEncoder, AuthProperties authProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authProperties = authProperties;
    }

    @Override
    public AppUser authenticate(String username, String password) {
        AppUser user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(username, username).orElseThrow(() -> new InvalidGrantException("Invalid login credentials"));

        validateUserCanLogin(user);

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            registerFailure(user);
            throw new InvalidGrantException("Invalid login credentials");
        }

        registerSuccess(user);
        return user;
    }

    @Override
    public AppUser create(AppUser user, String rawPassword) {
        if (userRepository.existsByUsernameIgnoreCase(user.getUsername())) {
            throw new ResourceConflictException("Username already exists");
        }
        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new ResourceConflictException("Email already exists");
        }
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        long now = nowEpoch();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return userRepository.save(user);
    }

    private void validateUserCanLogin(AppUser user) {
        long now = nowEpoch();
        if (user.getStatus() == AccountStatus.UNVERIFIED) {
            throw new InvalidGrantException("User is not verified");
        }
        if (user.getStatus() == AccountStatus.BLOCKED || user.getStatus() == AccountStatus.DELETED) {
            throw new InvalidGrantException("User is not allowed to login");
        }
        if (user.getBlockedUntil() != null && user.getBlockedUntil() > now) {
            throw new InvalidGrantException("Too many failed attempts. Try again later");
        }
    }

    private void registerFailure(AppUser user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= authProperties.login().maxAttempts()) {
            user.setBlockedUntil(nowEpoch() + authProperties.login().blockSeconds());
        }
        user.setUpdatedAt(nowEpoch());
        userRepository.save(user);
    }

    private void registerSuccess(AppUser user) {
        user.setFailedLoginAttempts(0);
        user.setBlockedUntil(null);
        user.setUpdatedAt(nowEpoch());
        userRepository.save(user);
    }

    private long nowEpoch() {
        return java.time.Instant.now().getEpochSecond();
    }
}
