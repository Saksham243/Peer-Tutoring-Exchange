package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {
    @Query(value = "select distinct o from TutoringOffer o join o.topicTags tag where lower(trim(tag)) = lower(trim(:tag))",
            countQuery = "select count(distinct o.id) from TutoringOffer o join o.topicTags tag where lower(trim(tag)) = lower(trim(:tag))")
    Page<TutoringOffer> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<TutoringOffer> findByOwner_Id(Long ownerId, Pageable pageable);
}
