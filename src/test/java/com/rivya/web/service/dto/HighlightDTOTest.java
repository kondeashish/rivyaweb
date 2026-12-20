package com.rivya.web.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class HighlightDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(HighlightDTO.class);
        HighlightDTO highlightDTO1 = new HighlightDTO();
        highlightDTO1.setId(1L);
        HighlightDTO highlightDTO2 = new HighlightDTO();
        assertThat(highlightDTO1).isNotEqualTo(highlightDTO2);
        highlightDTO2.setId(highlightDTO1.getId());
        assertThat(highlightDTO1).isEqualTo(highlightDTO2);
        highlightDTO2.setId(2L);
        assertThat(highlightDTO1).isNotEqualTo(highlightDTO2);
        highlightDTO1.setId(null);
        assertThat(highlightDTO1).isNotEqualTo(highlightDTO2);
    }
}
