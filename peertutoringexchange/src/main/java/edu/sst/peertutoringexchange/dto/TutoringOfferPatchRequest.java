package edu.sst.peertutoringexchange.dto;

public record TutoringOfferPatchRequest(
        String offerTitle,
        String description,
        String topicTags,
        Long tutorId) {
}
