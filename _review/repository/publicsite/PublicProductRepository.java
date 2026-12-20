package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.Product;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p where p.published = true order by p.sortOrder asc nulls last, p.id asc")
    List<Product> findPublished();

    @Query("select p from Product p where p.slug = :slug and p.published = true")
    Optional<Product> findPublishedBySlug(@Param("slug") String slug);

    @Query("select max(p.updatedAt) from Product p")
    Instant lastUpdated();

    @Query("select count(p) from Product p where p.sampleContent = true and p.published = true")
    long countPublishedSamples();
}
