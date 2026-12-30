package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
    @Query("select p from TutorProfile p where lower(p.contactEmail) = lower(:email)")
    Optional<TutorProfile> findByEmailIgnoreCase(@Param("email") String email);

    @Query(value = "select distinct p from TutorProfile p join p.subjectTags tag where lower(trim(tag)) = lower(trim(:tag))",
            countQuery = "select count(distinct p.id) from TutorProfile p join p.subjectTags tag where lower(trim(tag)) = lower(trim(:tag))")
    Page<TutorProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
