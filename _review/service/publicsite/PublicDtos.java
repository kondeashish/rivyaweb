package com.rivya.web.service.publicsite;

import java.util.List;
import java.util.Map;

/** Data shapes returned by the public website API (/api/public/**). Never contains internal-only fields. */
public final class PublicDtos {

    private PublicDtos() {}

    public record NavItem(String slug, String title) {}

    public record ImageView(String url, String alt) {}

    public record HighlightView(String title, String body, String icon) {}

    public record SiteInfo(
        Map<String, String> settings,
        List<NavItem> services,
        List<NavItem> products,
        String lastUpdated,
        String heroImageUrl,
        String ogImageUrl
    ) {}

    public record ServiceView(
        String slug,
        String title,
        String summary,
        String icon,
        String bodyHtml,
        List<String> offerings,
        String offeringsTitle,
        String metaDescription
    ) {}

    public record ProductView(
        Long id,
        String slug,
        String name,
        String tagline,
        String category,
        String summary,
        String icon,
        String bodyHtml,
        List<String> features,
        List<String> benefits,
        List<ImageView> images,
        String metaDescription
    ) {}

    public record PageView(String slug, String title, String metaDescription, String bodyHtml, String kind, String updatedAt) {}

    public record HomeView(List<HighlightView> strengths, List<ServiceView> services, List<ProductView> featuredProducts) {}

    public record AboutView(List<HighlightView> strengths, List<HighlightView> values, List<HighlightView> whys) {}

    public record SearchResult(String type, String title, String url, String text) {}

    public record SitemapView(List<NavItem> services, List<NavItem> products, List<NavItem> pages) {}

    public record FormToken(String token) {}

    /** Body of POST /api/public/enquiries. */
    public record EnquiryRequest(
        String name,
        String company,
        String email,
        String mobile,
        String serviceRequired,
        String message,
        Boolean consent,
        Long productId,
        String sourcePage,
        String token,
        String website
    ) {}

    public record EnquiryResponse(boolean ok, String message, Map<String, String> errors) {}
}
