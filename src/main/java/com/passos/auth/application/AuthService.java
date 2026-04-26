package com.passos.auth.application;

import com.passos.auth.domain.AuthRepository;
import com.passos.auth.domain.PasswordEncoder;
import com.passos.auth.domain.PlayerCredentials;

import java.util.Optional;
import java.util.UUID;

public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthRepository authRepository, PasswordEncoder passwordEncoder) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isRegistered(UUID playerUuid) {
        return authRepository.findByUuid(playerUuid).isPresent();
    }

    public RegistrationResult register(UUID playerUuid, String rawPassword, String confirmPassword) {
        if (!rawPassword.equals(confirmPassword)) {
            return RegistrationResult.PASSWORDS_DO_NOT_MATCH;
        }

        if (isRegistered(playerUuid)) {
            return RegistrationResult.ALREADY_REGISTERED;
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);
        PlayerCredentials credentials = new PlayerCredentials(playerUuid, hashedPassword);
        
        authRepository.save(credentials);
        
        return RegistrationResult.SUCCESS;
    }

    public LoginResult login(UUID playerUuid, String rawPassword) {
        Optional<PlayerCredentials> credentialsOpt = authRepository.findByUuid(playerUuid);
        
        if (!credentialsOpt.isPresent()) {
            return LoginResult.NOT_REGISTERED;
        }

        PlayerCredentials credentials = credentialsOpt.get();
        boolean passwordMatches = passwordEncoder.matches(rawPassword, credentials.getPasswordHash());

        if (passwordMatches) {
            return LoginResult.SUCCESS;
        } else {
            return LoginResult.WRONG_PASSWORD;
        }
    }

    public enum RegistrationResult {
        SUCCESS,
        PASSWORDS_DO_NOT_MATCH,
        ALREADY_REGISTERED
    }

    public enum LoginResult {
        SUCCESS,
        WRONG_PASSWORD,
        NOT_REGISTERED
    }
}
