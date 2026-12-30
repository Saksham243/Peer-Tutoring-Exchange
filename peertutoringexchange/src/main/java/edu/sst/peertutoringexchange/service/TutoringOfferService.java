package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        String title = validateText(request.offerTitle(), "offerTitle", 2, 100);
        String description = validateText(request.description(), "description", 5, 1000);
        List<String> tags = validateTags(request.topicTags());
        TutorProfile owner = findOwner(request.tutorId());

        TutoringOffer offer = new TutoringOffer();
        offer.setOfferTitle(title);
        offer.setDescription(description);
        offer.setTopicTags(tags);
        offer.setOwner(owner);
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(findOffer(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        String title = validateText(request.offerTitle(), "offerTitle", 2, 100);
        String description = validateText(request.description(), "description", 5, 1000);
        List<String> tags = validateTags(request.topicTags());
        TutoringOffer offer = findOffer(id);
        TutorProfile owner = findOwner(request.tutorId());

        offer.setOfferTitle(title);
        offer.setDescription(description);
        offer.setTopicTags(tags);
        offer.setOwner(owner);
        return toResponse(repository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        String title = request.isOfferTitleSupplied()
                ? validateText(request.offerTitle(), "offerTitle", 2, 100) : null;
        String description = request.isDescriptionSupplied()
                ? validateText(request.description(), "description", 5, 1000) : null;
        List<String> tags = request.isTopicTagsSupplied() ? validateTags(request.topicTags()) : null;
        if (request.isTutorIdSupplied()
                && (request.tutorId() == null || request.tutorId() <= 0)) {
            throw new InvalidRequestException("tutorId must be a positive integer");
        }

        TutoringOffer offer = findOffer(id);
        TutorProfile owner = request.isTutorIdSupplied() ? findOwner(request.tutorId()) : null;
        if (title != null) {
            offer.setOfferTitle(title);
        }
        if (description != null) {
            offer.setDescription(description);
        }
        if (request.isTopicTagsSupplied()) {
            offer.setTopicTags(tags);
        }
        if (owner != null) {
            offer.setOwner(owner);
        }
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        String validTag = validateText(tag, "tag", 1, 40);
        return toPage(repository.findDistinctByTag(validTag, pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        findOwner(ownerId);
        return toPage(repository.findByOwner_Id(ownerId, pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private TutoringOffer findOffer(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TutoringOfferNotFoundException(
                        "Tutoring offer not found: " + id));
    }

    private TutorProfile findOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new InvalidRequestException("tutorId must be a positive integer");
        }
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new TutorProfileNotFoundException(
                        "Tutor profile not found: " + ownerId));
    }

    private String validateText(String value, String field, int min, int max) {
        if (value == null) {
            throw new InvalidRequestException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(
                    field + " must contain between " + min + " and " + max + " characters after trimming");
        }
        return trimmed;
    }

    private List<String> validateTags(List<String> values) {
        if (values == null) {
            throw new InvalidRequestException("topicTags is required");
        }
        if (values.size() > 10) {
            throw new InvalidRequestException("topicTags must contain at most 10 tags");
        }
        return values.stream().map(value -> validateText(value, "topicTags tag", 1, 40)).toList();
    }

    private TutoringOfferPageResponse toPage(Page<TutoringOffer> result) {
        return new TutoringOfferPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(),
                result.getTotalElements() == 0 || result.isLast());
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getOfferTitle(),
                offer.getDescription(),
                String.join(",", offer.getTopicTags()),
                offer.getOwner().getId());
    }
}
