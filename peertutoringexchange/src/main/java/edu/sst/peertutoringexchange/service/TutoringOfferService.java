package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository repository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(TutoringOfferRepository repository,
                                TutorProfileRepository tutorProfileRepository) {
        this.repository = repository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        checkText(request.offerTitle(), "Offer title");
        checkText(request.description(), "Description");
        checkText(request.topicTags(), "Topic tags");
        TutorProfile owner = findOwner(request.tutorId());

        TutoringOffer offer = new TutoringOffer();
        offer.setOfferTitle(request.offerTitle().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(request.topicTags().trim());
        offer.setOwner(owner);
        return toResponse(repository.save(offer));
    }

    public List<TutoringOfferResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public TutoringOfferResponse findById(Long id) {
        return toResponse(findOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        checkText(request.offerTitle(), "Offer title");
        checkText(request.description(), "Description");
        checkText(request.topicTags(), "Topic tags");
        TutoringOffer offer = findOffer(id);
        TutorProfile owner = findOwner(request.tutorId());

        offer.setOfferTitle(request.offerTitle().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(request.topicTags().trim());
        offer.setOwner(owner);
        return toResponse(repository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = findOffer(id);

        if (request.offerTitle() != null) {
            checkText(request.offerTitle(), "Offer title");
            offer.setOfferTitle(request.offerTitle().trim());
        }
        if (request.description() != null) {
            checkText(request.description(), "Description");
            offer.setDescription(request.description().trim());
        }
        if (request.topicTags() != null) {
            checkText(request.topicTags(), "Topic tags");
            offer.setTopicTags(request.topicTags().trim());
        }
        if (request.tutorId() != null) {
            offer.setOwner(findOwner(request.tutorId()));
        }
        return toResponse(repository.save(offer));
    }

    public List<TutoringOfferResponse> searchByTag(String tag) {
        checkText(tag, "Tag");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        findOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private TutoringOffer findOffer(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutoring offer not found: " + id));
    }

    private TutorProfile findOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Tutor id is required");
        }
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + ownerId));
    }

    private void checkText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, label + " is required");
        }
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getOfferTitle(),
                offer.getDescription(),
                offer.getTopicTags(),
                offer.getOwner().getId());
    }
}
