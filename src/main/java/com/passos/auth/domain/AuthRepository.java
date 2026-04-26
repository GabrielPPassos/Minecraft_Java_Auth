package com.passos.auth.domain;

import java.util.Optional;
import java.util.UUID;

public interface AuthRepository {

    void save(PlayerCredentials credentials);

    Optional<PlayerCredentials> findByUuid(UUID playerUuid);
}
