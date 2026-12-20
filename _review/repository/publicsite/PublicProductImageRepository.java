package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.ProductImage;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicProductImageRepository extends JpaRepository<ProductImage, Long> {
    /** Image ids and alt texts only (no image bytes), for published products. */
    @Query(
        "select new com.rivya.web.repository.publicsite.ImageRef(i.id, i.altText, i.product.id) " +
        "from ProductImage i where i.product.id in :productIds and i.product.published = true " +
        "order by i.sortOrder asc nulls last, i.id asc"
    )
    List<ImageRef> findRefs(@Param("productIds") Collection<Long> productIds);

    @Query("select i from ProductImage i join fetch i.product p where i.id = :id and p.published = true")
    java.util.Optional<ProductImage> findPublishedImage(@Param("id") Long id);
}
