package edu.sst.peertutoringexchange.dto;

public record TutoringOfferResponse(
        Long id,
        String offerTitle,
        String description,
        String topicTags,
        Long tutorId) {
}
