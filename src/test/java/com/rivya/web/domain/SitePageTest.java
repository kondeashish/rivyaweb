package com.rivya.web.domain;

import static com.rivya.web.domain.SitePageTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SitePageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SitePage.class);
        SitePage sitePage1 = getSitePageSample1();
        SitePage sitePage2 = new SitePage();
        assertThat(sitePage1).isNotEqualTo(sitePage2);

        sitePage2.setId(sitePage1.getId());
        assertThat(sitePage1).isEqualTo(sitePage2);

        sitePage2 = getSitePageSample2();
        assertThat(sitePage1).isNotEqualTo(sitePage2);
    }
}
