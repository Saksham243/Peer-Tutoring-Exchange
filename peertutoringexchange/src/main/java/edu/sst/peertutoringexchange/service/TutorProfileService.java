package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        checkText(request.tutorName(), "Tutor name");
        checkText(request.contactEmail(), "Contact email");
        checkText(request.bio(), "Bio");
        checkText(request.subjectTags(), "Subject tags");
        checkDuplicateEmail(request.contactEmail(), null);

        TutorProfile profile = new TutorProfile();
        profile.setTutorName(request.tutorName().trim());
        profile.setContactEmail(request.contactEmail().trim());
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(request.subjectTags().trim());
        return toResponse(repository.save(profile));
    }

    public List<TutorProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public TutorProfileResponse findById(Long id) {
        return toResponse(findProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        checkText(request.tutorName(), "Tutor name");
        checkText(request.contactEmail(), "Contact email");
        checkText(request.bio(), "Bio");
        checkText(request.subjectTags(), "Subject tags");
        TutorProfile profile = findProfile(id);
        checkDuplicateEmail(request.contactEmail(), profile.getId());

        profile.setTutorName(request.tutorName().trim());
        profile.setContactEmail(request.contactEmail().trim());
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(request.subjectTags().trim());
        return toResponse(repository.save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = findProfile(id);

        if (request.tutorName() != null) {
            checkText(request.tutorName(), "Tutor name");
            profile.setTutorName(request.tutorName().trim());
        }
        if (request.contactEmail() != null) {
            checkText(request.contactEmail(), "Contact email");
            checkDuplicateEmail(request.contactEmail(), profile.getId());
            profile.setContactEmail(request.contactEmail().trim());
        }
        if (request.bio() != null) {
            checkText(request.bio(), "Bio");
            profile.setBio(request.bio().trim());
        }
        if (request.subjectTags() != null) {
            checkText(request.subjectTags(), "Subject tags");
            profile.setSubjectTags(request.subjectTags().trim());
        }
        return toResponse(repository.save(profile));
    }

    public List<TutorProfileResponse> searchByTag(String tag) {
        checkText(tag, "Tag");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private TutorProfile findProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));
    }

    private void checkDuplicateEmail(String email, Long existingId) {
        Optional<TutorProfile> duplicate = repository.findByEmailIgnoreCase(email.trim());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(existingId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Contact email already exists: " + email);
        }
    }

    private void checkText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, label + " is required");
        }
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getTutorName(),
                profile.getContactEmail(),
                profile.getBio(),
                profile.getSubjectTags());
    }
}
