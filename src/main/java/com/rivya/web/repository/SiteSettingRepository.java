package com.rivya.web.repository;

import com.rivya.web.domain.SiteSetting;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SiteSetting entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SiteSettingRepository extends JpaRepository<SiteSetting, Long>, JpaSpecificationExecutor<SiteSetting> {}
