package com.rivya.web.service.mapper;

import com.rivya.web.domain.SitePage;
import com.rivya.web.service.dto.SitePageDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SitePage} and its DTO {@link SitePageDTO}.
 */
@Mapper(componentModel = "spring")
public interface SitePageMapper extends EntityMapper<SitePageDTO, SitePage> {}
