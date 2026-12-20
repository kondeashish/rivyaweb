package com.rivya.web.repository.publicsite;

import com.rivya.web.domain.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicMediaRepository extends JpaRepository<MediaAsset, Long> {}
