package com.rivya.web.service.mapper;

import com.rivya.web.domain.Highlight;
import com.rivya.web.service.dto.HighlightDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Highlight} and its DTO {@link HighlightDTO}.
 */
@Mapper(componentModel = "spring")
public interface HighlightMapper extends EntityMapper<HighlightDTO, Highlight> {}
