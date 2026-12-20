package com.rivya.web.service.mapper;

import com.rivya.web.domain.SiteSetting;
import com.rivya.web.service.dto.SiteSettingDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SiteSetting} and its DTO {@link SiteSettingDTO}.
 */
@Mapper(componentModel = "spring")
public interface SiteSettingMapper extends EntityMapper<SiteSettingDTO, SiteSetting> {}
