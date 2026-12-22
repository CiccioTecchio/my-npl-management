package dev.francescovicidomini.npl_backend.dtos;

import java.time.LocalDate;

public record CustomerResponse(String taxCode, String firstName, String lastName, LocalDate dateOfBirth,
    String placeOfBirth, String municipalityOfResidence) {
}
