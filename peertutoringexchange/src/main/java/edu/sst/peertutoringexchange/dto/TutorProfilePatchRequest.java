package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;

public record TutorProfilePatchRequest(
        String tutorName,
        @Email String contactEmail,
        String bio,
        String subjectTags) {
}
