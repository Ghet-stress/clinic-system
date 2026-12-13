package com.clinic.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Represents a doctor profile in the system.
 */
public record Doctor(
    long id,
    String fullName,
    String professionalLicenseNumber,
    String specialty,
    Optional<String> specialtyLicense,
    String university,
    String phone,
    String email,
    String clinicName,
    String clinicAddress,
    Optional<byte[]> signatureImage,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

    public static final Doctor EMPTY = new Doctor(0, "", "", "", Optional.empty(), "", "", "", "", "", Optional.empty(), true, LocalDateTime.MIN, LocalDateTime.MIN);
}
