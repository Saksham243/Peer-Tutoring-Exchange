package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record TutorProfileReplaceRequest(
        @NotBlank String tutorName,
        @NotBlank @Email String contactEmail,
        @NotBlank String bio,
        @NotBlank String subjectTags) {
}
