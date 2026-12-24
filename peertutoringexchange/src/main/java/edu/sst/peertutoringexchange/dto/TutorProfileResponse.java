package edu.sst.peertutoringexchange.dto;

public record TutorProfileResponse(
        Long id,
        String tutorName,
        String contactEmail,
        String bio,
        String subjectTags) {
}
