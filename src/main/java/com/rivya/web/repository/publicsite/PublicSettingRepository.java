package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.SiteSetting;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/** Read-only queries used by the public website. The CMS uses the generated SiteSettingRepository. */
@Repository
public interface PublicSettingRepository extends JpaRepository<SiteSetting, Long> {
    @Query("select s from SiteSetting s")
    List<SiteSetting> findAllSettings();

    @Query("select max(s.updatedAt) from SiteSetting s")
    Instant lastUpdated();
}
