package com.rivya.web.service.mapper;

import static com.rivya.web.domain.ServiceOfferingAsserts.*;
import static com.rivya.web.domain.ServiceOfferingTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceOfferingMapperTest {

    private ServiceOfferingMapper serviceOfferingMapper;

    @BeforeEach
    void setUp() {
        serviceOfferingMapper = new ServiceOfferingMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getServiceOfferingSample1();
        var actual = serviceOfferingMapper.toEntity(serviceOfferingMapper.toDto(expected));
        assertServiceOfferingAllPropertiesEquals(expected, actual);
    }
}
