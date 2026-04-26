package com.passos.auth.domain;

import java.util.UUID;

public class PlayerCredentials {

    private final UUID playerUuid;
    private final String passwordHash;

    public PlayerCredentials(UUID playerUuid, String passwordHash) {
        if (playerUuid == null) {
            throw new IllegalArgumentException("Player UUID cannot be null");
        }
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty");
        }
        this.playerUuid = playerUuid;
        this.passwordHash = passwordHash;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
