package com.rivya.web.service.mapper;

import com.rivya.web.domain.ServiceOffering;
import com.rivya.web.service.dto.ServiceOfferingDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ServiceOffering} and its DTO {@link ServiceOfferingDTO}.
 */
@Mapper(componentModel = "spring")
public interface ServiceOfferingMapper extends EntityMapper<ServiceOfferingDTO, ServiceOffering> {}
