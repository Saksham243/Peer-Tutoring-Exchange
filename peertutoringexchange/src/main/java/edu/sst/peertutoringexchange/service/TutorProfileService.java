package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String tutorName = validateText(request.tutorName(), "tutorName", 2, 100);
        String email = validateEmail(request.contactEmail());
        String bio = validateText(request.bio(), "bio", 5, 1000);
        List<String> tags = validateTags(request.subjectTags(), "subjectTags", true);
        checkDuplicateEmail(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setTutorName(tutorName);
        profile.setContactEmail(email);
        profile.setBio(bio);
        profile.setSubjectTags(tags);
        return toResponse(saveProfile(profile, email));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(findProfile(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        String tutorName = validateText(request.tutorName(), "tutorName", 2, 100);
        String email = validateEmail(request.contactEmail());
        String bio = validateText(request.bio(), "bio", 5, 1000);
        List<String> tags = validateTags(request.subjectTags(), "subjectTags", true);
        TutorProfile profile = findProfile(id);
        checkDuplicateEmail(email, profile.getId());

        profile.setTutorName(tutorName);
        profile.setContactEmail(email);
        profile.setBio(bio);
        profile.setSubjectTags(tags);
        return toResponse(saveProfile(profile, email));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        String tutorName = request.isTutorNameSupplied()
                ? validateText(request.tutorName(), "tutorName", 2, 100) : null;
        String email = request.isContactEmailSupplied()
                ? validateEmail(request.contactEmail()) : null;
        String bio = request.isBioSupplied()
                ? validateText(request.bio(), "bio", 5, 1000) : null;
        List<String> tags = request.isSubjectTagsSupplied()
                ? validateTags(request.subjectTags(), "subjectTags", true) : null;

        TutorProfile profile = findProfile(id);
        if (email != null) {
            checkDuplicateEmail(email, profile.getId());
        }
        if (tutorName != null) {
            profile.setTutorName(tutorName);
        }
        if (email != null) {
            profile.setContactEmail(email);
        }
        if (bio != null) {
            profile.setBio(bio);
        }
        if (request.isSubjectTagsSupplied()) {
            profile.setSubjectTags(tags);
        }
        return toResponse(saveProfile(profile, email));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        String validTag = validateText(tag, "tag", 1, 40);
        return toPage(repository.findDistinctByTag(validTag, pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private TutorProfile findProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TutorProfileNotFoundException(
                        "Tutor profile not found: " + id));
    }

    private void checkDuplicateEmail(String email, Long existingId) {
        Optional<TutorProfile> duplicate = repository.findByEmailIgnoreCase(email);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(existingId)) {
            throw new DuplicateTutorProfileEmailException(
                    "Contact email already exists: " + email);
        }
    }

    private TutorProfile saveProfile(TutorProfile profile, String email) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTutorProfileEmailException(
                    "Contact email already exists: " + email);
        }
    }

    private String validateEmail(String value) {
        if (value == null || value.trim().isEmpty() || value.trim().length() > 254
                || !value.trim().matches("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$")) {
            throw new InvalidRequestException("contactEmail must be a valid email address of at most 254 characters");
        }
        return value.trim();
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

    private List<String> validateTags(List<String> values, String field, boolean required) {
        if (values == null) {
            if (required) {
                throw new InvalidRequestException(field + " is required");
            }
            return List.of();
        }
        if (values.size() > 10) {
            throw new InvalidRequestException(field + " must contain at most 10 tags");
        }
        return values.stream().map(value -> validateText(value, field + " tag", 1, 40)).toList();
    }

    private TutorProfilePageResponse toPage(Page<TutorProfile> result) {
        return new TutorProfilePageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(),
                result.getTotalElements() == 0 || result.isLast());
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getTutorName(),
                profile.getContactEmail(),
                profile.getBio(),
                String.join(",", profile.getSubjectTags()));
    }
}
