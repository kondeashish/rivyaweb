package com.rivya.web.service.publicsite;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SeoPageRendererTest {

    @Test
    void replacesRootChildrenIncludingNestedDivs() {
        String tpl = "<html><body><div id=\"root\"><div class=\"app-loading\"><div class=\"lds\"></div></div></div><script src=\"/app/main.js\"></script></body></html>";
        String out = SeoPageRenderer.replaceRoot(tpl, "<main>Hi</main>");
        assertThat(out).isEqualTo("<html><body><div id=\"root\"><main>Hi</main></div><script src=\"/app/main.js\"></script></body></html>");
    }

    @Test
    void createsRootWhenMissing() {
        assertThat(SeoPageRenderer.replaceRoot("<html><body class=\"x\"></body></html>", "A")).isEqualTo("<html><body class=\"x\"><div id=\"root\">A</div></body></html>");
    }

    @Test
    void readsQueryParameter() {
        assertThat(SeoPageRenderer.param("q=cloud+hosting&x=1", "q")).isEqualTo("cloud hosting");
        assertThat(SeoPageRenderer.param(null, "q")).isEmpty();
        assertThat(SeoPageRenderer.param("q=%E0%A4", "q")).isNotNull();
    }
}
