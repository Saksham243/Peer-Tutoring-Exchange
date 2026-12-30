package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import edu.sst.peertutoringexchange.validation.TrimmedSize;

public class TutoringOfferPatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String offerTitle;
    @TrimmedSize(min = 5, max = 1000)
    private String description;
    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> topicTags;
    @Positive
    private Long tutorId;
    private boolean offerTitleSupplied;
    private boolean descriptionSupplied;
    private boolean topicTagsSupplied;
    private boolean tutorIdSupplied;

    public String offerTitle() {
        return offerTitle;
    }

    @JsonSetter("offerTitle")
    public void setOfferTitle(String offerTitle) {
        this.offerTitleSupplied = true;
        this.offerTitle = offerTitle;
    }

    public String description() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.descriptionSupplied = true;
        this.description = description;
    }

    public List<String> topicTags() {
        return topicTags;
    }

    @JsonSetter("topicTags")
    public void setTopicTags(List<String> topicTags) {
        this.topicTagsSupplied = true;
        this.topicTags = topicTags;
    }

    public Long tutorId() {
        return tutorId;
    }

    @JsonSetter("tutorId")
    public void setTutorId(Long tutorId) {
        this.tutorIdSupplied = true;
        this.tutorId = tutorId;
    }

    public boolean isOfferTitleSupplied() {
        return offerTitleSupplied;
    }

    public boolean isDescriptionSupplied() {
        return descriptionSupplied;
    }

    public boolean isTopicTagsSupplied() {
        return topicTagsSupplied;
    }

    public boolean isTutorIdSupplied() {
        return tutorIdSupplied;
    }
}
