package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TutoringOfferReplaceRequest(
        @NotBlank String offerTitle,
        @NotBlank String description,
        @NotBlank String topicTags,
        @NotNull Long tutorId) {
}
