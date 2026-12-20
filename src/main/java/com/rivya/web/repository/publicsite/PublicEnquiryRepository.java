package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.Enquiry;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicEnquiryRepository extends JpaRepository<Enquiry, Long> {
    @Query("select count(e) from Enquiry e where e.ipHash = :ipHash and e.createdAt > :since")
    long countRecent(@Param("ipHash") String ipHash, @Param("since") Instant since);
}
