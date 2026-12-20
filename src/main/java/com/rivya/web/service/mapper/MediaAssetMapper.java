package com.rivya.web.service.mapper;

import com.rivya.web.domain.MediaAsset;
import com.rivya.web.service.dto.MediaAssetDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link MediaAsset} and its DTO {@link MediaAssetDTO}.
 */
@Mapper(componentModel = "spring")
public interface MediaAssetMapper extends EntityMapper<MediaAssetDTO, MediaAsset> {}
