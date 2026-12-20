package com.rivya.web.service.mapper;

import static com.rivya.web.domain.SitePageAsserts.*;
import static com.rivya.web.domain.SitePageTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SitePageMapperTest {

    private SitePageMapper sitePageMapper;

    @BeforeEach
    void setUp() {
        sitePageMapper = new SitePageMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSitePageSample1();
        var actual = sitePageMapper.toEntity(sitePageMapper.toDto(expected));
        assertSitePageAllPropertiesEquals(expected, actual);
    }
}
