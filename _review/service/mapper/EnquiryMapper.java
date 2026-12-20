package com.rivya.web.service.mapper;

import com.rivya.web.domain.Enquiry;
import com.rivya.web.domain.Product;
import com.rivya.web.service.dto.EnquiryDTO;
import com.rivya.web.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Enquiry} and its DTO {@link EnquiryDTO}.
 */
@Mapper(componentModel = "spring")
public interface EnquiryMapper extends EntityMapper<EnquiryDTO, Enquiry> {
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    EnquiryDTO toDto(Enquiry s);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
