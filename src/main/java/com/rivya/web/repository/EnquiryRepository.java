package com.rivya.web.repository;

import com.rivya.web.domain.Enquiry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Enquiry entity.
 */
@Repository
public interface EnquiryRepository extends JpaRepository<Enquiry, Long>, JpaSpecificationExecutor<Enquiry> {
    default Optional<Enquiry> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Enquiry> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Enquiry> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select enquiry from Enquiry enquiry left join fetch enquiry.product",
        countQuery = "select count(enquiry) from Enquiry enquiry"
    )
    Page<Enquiry> findAllWithToOneRelationships(Pageable pageable);

    @Query("select enquiry from Enquiry enquiry left join fetch enquiry.product")
    List<Enquiry> findAllWithToOneRelationships();

    @Query("select enquiry from Enquiry enquiry left join fetch enquiry.product where enquiry.id =:id")
    Optional<Enquiry> findOneWithToOneRelationships(@Param("id") Long id);
}
