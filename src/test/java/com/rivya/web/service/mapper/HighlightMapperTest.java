package com.rivya.web.service.mapper;

import static com.rivya.web.domain.HighlightAsserts.*;
import static com.rivya.web.domain.HighlightTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HighlightMapperTest {

    private HighlightMapper highlightMapper;

    @BeforeEach
    void setUp() {
        highlightMapper = new HighlightMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getHighlightSample1();
        var actual = highlightMapper.toEntity(highlightMapper.toDto(expected));
        assertHighlightAllPropertiesEquals(expected, actual);
    }
}
