package com.clinic.domain;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Represents a system user with credentials and role.
 */
public record User(
    long id,
    String username,
    Optional<String> passwordHash,
    UserRole role,
    Optional<Long> doctorId,
    boolean active,
    int failedAttempts,
    Optional<LocalDateTime> lockedUntil) {

    public static final User EMPTY = new User(0, "", Optional.empty(), UserRole.ASSISTANT, Optional.empty(), false, 0, Optional.empty());
}
