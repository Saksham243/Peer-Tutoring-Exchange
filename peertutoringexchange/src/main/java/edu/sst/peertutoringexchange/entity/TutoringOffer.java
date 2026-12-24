package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String offerTitle;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String topicTags;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    public TutoringOffer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOfferTitle() {
        return offerTitle;
    }

    public void setOfferTitle(String offerTitle) {
        this.offerTitle = offerTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(String topicTags) {
        this.topicTags = topicTags;
    }

    public TutorProfile getOwner() {
        return owner;
    }

    public void setOwner(TutorProfile owner) {
        this.owner = owner;
    }
}
