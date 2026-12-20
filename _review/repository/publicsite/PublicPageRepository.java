package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.SitePage;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicPageRepository extends JpaRepository<SitePage, Long> {
    @Query("select p from SitePage p where p.published = true order by p.kind asc, p.sortOrder asc nulls last, p.title asc")
    List<SitePage> findPublished();

    @Query("select p from SitePage p where p.slug = :slug and p.published = true")
    Optional<SitePage> findPublishedBySlug(@Param("slug") String slug);

    @Query("select max(p.updatedAt) from SitePage p")
    Instant lastUpdated();
}
