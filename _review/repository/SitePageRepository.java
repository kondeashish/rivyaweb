package com.rivya.web.repository;

import com.rivya.web.domain.SitePage;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SitePage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SitePageRepository extends JpaRepository<SitePage, Long> {}
