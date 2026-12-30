package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import edu.sst.peertutoringexchange.validation.TrimmedSize;

public record TutorProfileReplaceRequest(
        @NotBlank @TrimmedSize(min = 2, max = 100) String tutorName,
        @NotBlank @Email @TrimmedSize(min = 1, max = 254) String contactEmail,
        @NotBlank @TrimmedSize(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) List<@NotBlank @TrimmedSize(min = 1, max = 40) String> subjectTags) {
}
