package com.rivya.web.service.mapper;

import static com.rivya.web.domain.EnquiryAsserts.*;
import static com.rivya.web.domain.EnquiryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EnquiryMapperTest {

    private EnquiryMapper enquiryMapper;

    @BeforeEach
    void setUp() {
        enquiryMapper = new EnquiryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEnquirySample1();
        var actual = enquiryMapper.toEntity(enquiryMapper.toDto(expected));
        assertEnquiryAllPropertiesEquals(expected, actual);
    }
}
