package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import edu.sst.peertutoringexchange.validation.TrimmedSize;

public class TutorProfilePatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String tutorName;
    @Email
    @TrimmedSize(min = 1, max = 254)
    private String contactEmail;
    @TrimmedSize(min = 5, max = 1000)
    private String bio;
    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> subjectTags;
    private boolean tutorNameSupplied;
    private boolean contactEmailSupplied;
    private boolean bioSupplied;
    private boolean subjectTagsSupplied;

    public String tutorName() {
        return tutorName;
    }

    @JsonSetter("tutorName")
    public void setTutorName(String tutorName) {
        this.tutorNameSupplied = true;
        this.tutorName = tutorName;
    }

    public String contactEmail() {
        return contactEmail;
    }

    @JsonSetter("contactEmail")
    public void setContactEmail(String contactEmail) {
        this.contactEmailSupplied = true;
        this.contactEmail = contactEmail;
    }

    public String bio() {
        return bio;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bioSupplied = true;
        this.bio = bio;
    }

    public List<String> subjectTags() {
        return subjectTags;
    }

    @JsonSetter("subjectTags")
    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTagsSupplied = true;
        this.subjectTags = subjectTags;
    }

    public boolean isTutorNameSupplied() {
        return tutorNameSupplied;
    }

    public boolean isContactEmailSupplied() {
        return contactEmailSupplied;
    }

    public boolean isBioSupplied() {
        return bioSupplied;
    }

    public boolean isSubjectTagsSupplied() {
        return subjectTagsSupplied;
    }
}
