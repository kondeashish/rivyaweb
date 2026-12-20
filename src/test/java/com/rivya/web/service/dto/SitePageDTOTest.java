package com.rivya.web.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SitePageDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SitePageDTO.class);
        SitePageDTO sitePageDTO1 = new SitePageDTO();
        sitePageDTO1.setId(1L);
        SitePageDTO sitePageDTO2 = new SitePageDTO();
        assertThat(sitePageDTO1).isNotEqualTo(sitePageDTO2);
        sitePageDTO2.setId(sitePageDTO1.getId());
        assertThat(sitePageDTO1).isEqualTo(sitePageDTO2);
        sitePageDTO2.setId(2L);
        assertThat(sitePageDTO1).isNotEqualTo(sitePageDTO2);
        sitePageDTO1.setId(null);
        assertThat(sitePageDTO1).isNotEqualTo(sitePageDTO2);
    }
}
