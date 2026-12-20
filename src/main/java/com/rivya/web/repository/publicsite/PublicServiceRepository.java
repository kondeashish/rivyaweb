package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.ServiceOffering;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicServiceRepository extends JpaRepository<ServiceOffering, Long> {
    @Query("select s from ServiceOffering s where s.published = true order by s.sortOrder asc nulls last, s.id asc")
    List<ServiceOffering> findPublished();

    @Query("select s from ServiceOffering s where s.slug = :slug and s.published = true")
    Optional<ServiceOffering> findPublishedBySlug(@Param("slug") String slug);

    @Query("select max(s.updatedAt) from ServiceOffering s")
    Instant lastUpdated();
}
