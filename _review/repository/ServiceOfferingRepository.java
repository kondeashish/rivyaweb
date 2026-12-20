package com.rivya.web.repository;

import com.rivya.web.domain.ServiceOffering;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ServiceOffering entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {}
