package com.rivya.web.service.publicsite;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PublicRoutesTest {

    @Test
    void separatesCmsAndPublicPaths() {
        assertThat(PublicRoutes.isCms("/admin/user-management")).isTrue();
        assertThat(PublicRoutes.isCms("/product/5/edit")).isTrue();
        assertThat(PublicRoutes.isCms("/login")).isTrue();
        assertThat(PublicRoutes.isCms("/products/rivya-e-office")).isFalse();
        assertThat(PublicRoutes.isCms("/")).isFalse();
        assertThat(PublicRoutes.isCms("/privacy-policy")).isFalse();
    }

    @Test
    void normalisesPaths() {
        assertThat(PublicRoutes.normalise("/about/")).isEqualTo("/about");
        assertThat(PublicRoutes.normalise("")).isEqualTo("/");
        assertThat(PublicRoutes.firstSegment("/services/x")).isEqualTo("services");
    }
}
