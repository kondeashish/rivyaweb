package com.rivya.web.web.publicsite;

import com.rivya.web.service.publicsite.MarkdownRenderer;
import com.rivya.web.service.publicsite.PublicContentService;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** sitemap.xml and robots.txt for search engines. */
@RestController
public class SitemapController {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC);
    private final PublicContentService content;

    public SitemapController(PublicContentService content) {
        this.content = content;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        StringBuilder x = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (Map.Entry<String, Instant> e : content.sitemapEntries().entrySet()) {
            x.append("  <url><loc>").append(MarkdownRenderer.escape(content.baseUrl() + e.getKey())).append("</loc>");
            if (e.getValue() != null) {
                x.append("<lastmod>").append(DAY.format(e.getValue())).append("</lastmod>");
            }
            x.append("</url>\n");
        }
        return x.append("</urlset>\n").toString();
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots() {
        return "User-agent: *\nAllow: /\nDisallow: /api/\nDisallow: /cms\nDisallow: /admin\nDisallow: /login\nDisallow: /search\nDisallow: /thank-you\n\nSitemap: " + content.baseUrl() + "/sitemap.xml\n";
    }
}
