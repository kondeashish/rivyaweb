package com.rivya.web.service.publicsite;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class MarkdownRendererTest {

    private static final Map<String, String> S = Map.of("company_name", "Rivya <LLP>");

    @Test
    void escapesHtmlTypedByEditors() {
        String html = MarkdownRenderer.render("Hello <script>alert(1)</script>", S, "https://x.in");
        assertThat(html).doesNotContain("<script>").contains("&lt;script&gt;");
    }

    @Test
    void rendersHeadingsListsAndInline() {
        String html = MarkdownRenderer.render("## Title\n- **one**\n- *two*\n\n1. a\n2. b", S, "https://x.in");
        assertThat(html).contains("<h2>Title</h2>").contains("<ul><li><strong>one</strong></li><li><em>two</em></li></ul>").contains("<ol><li>a</li><li>b</li></ol>");
    }

    @Test
    void allowsOnlySafeLinks() {
        String html = MarkdownRenderer.render("[ok](/privacy-policy) [ext](https://nvaccess.org) [bad](javascript:alert(1))", S, "https://x.in");
        assertThat(html).contains("<a href=\"/privacy-policy\">ok</a>").contains("class=\"ext\"").doesNotContain("javascript:");
    }

    @Test
    void replacesTokensWithEscapedSettings() {
        assertThat(MarkdownRenderer.render("By {{company_name}} {{missing}}", S, "")).contains("Rivya &lt;LLP&gt;").contains("[missing]");
    }

    @Test
    void rendersTables() {
        String html = MarkdownRenderer.render("| A | B |\n| --- | --- |\n| 1 | 2 |", S, "");
        assertThat(html).contains("<th scope=\"col\">A</th>").contains("<td>2</td>");
    }
}
