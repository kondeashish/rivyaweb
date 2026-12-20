package com.rivya.web.service.publicsite;

import com.rivya.web.config.RivyaProperties;
import com.rivya.web.domain.Highlight;
import com.rivya.web.domain.Product;
import com.rivya.web.domain.ServiceOffering;
import com.rivya.web.domain.SitePage;
import com.rivya.web.domain.SiteSetting;
import com.rivya.web.domain.enumeration.HighlightGroup;
import com.rivya.web.repository.publicsite.ImageRef;
import com.rivya.web.repository.publicsite.PublicHighlightRepository;
import com.rivya.web.repository.publicsite.PublicPageRepository;
import com.rivya.web.repository.publicsite.PublicProductImageRepository;
import com.rivya.web.repository.publicsite.PublicProductRepository;
import com.rivya.web.repository.publicsite.PublicServiceRepository;
import com.rivya.web.repository.publicsite.PublicSettingRepository;
import com.rivya.web.service.publicsite.PublicDtos.AboutView;
import com.rivya.web.service.publicsite.PublicDtos.HighlightView;
import com.rivya.web.service.publicsite.PublicDtos.HomeView;
import com.rivya.web.service.publicsite.PublicDtos.ImageView;
import com.rivya.web.service.publicsite.PublicDtos.NavItem;
import com.rivya.web.service.publicsite.PublicDtos.PageView;
import com.rivya.web.service.publicsite.PublicDtos.ProductView;
import com.rivya.web.service.publicsite.PublicDtos.SearchResult;
import com.rivya.web.service.publicsite.PublicDtos.ServiceView;
import com.rivya.web.service.publicsite.PublicDtos.SiteInfo;
import com.rivya.web.service.publicsite.PublicDtos.SitemapView;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only content for the public website. Results are short-lived cached for 30 seconds. */
@Service
@Transactional(readOnly = true)
public class PublicContentService {

    /** Settings that must never be exposed publicly. */
    public static final Set<String> PRIVATE_SETTINGS = Set.of("enquiry_email");

    public static final String DEFAULT_OG_IMAGE = "/content/public-site/img/og-default.png";
    private static final long CACHE_MS = 30_000;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));

    private final PublicSettingRepository settingRepository;
    private final PublicServiceRepository serviceRepository;
    private final PublicProductRepository productRepository;
    private final PublicProductImageRepository imageRepository;
    private final PublicHighlightRepository highlightRepository;
    private final PublicPageRepository pageRepository;
    private final RivyaProperties props;

    private volatile Map<String, String> settingsCache = Map.of();
    private volatile long settingsLoadedAt = 0;

    public PublicContentService(
        PublicSettingRepository settingRepository,
        PublicServiceRepository serviceRepository,
        PublicProductRepository productRepository,
        PublicProductImageRepository imageRepository,
        PublicHighlightRepository highlightRepository,
        PublicPageRepository pageRepository,
        RivyaProperties props
    ) {
        this.settingRepository = settingRepository;
        this.serviceRepository = serviceRepository;
        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
        this.highlightRepository = highlightRepository;
        this.pageRepository = pageRepository;
        this.props = props;
    }

    /* ---------------- settings ---------------- */

    /** All settings including private ones. For server-side use only. */
    public Map<String, String> allSettings() {
        long now = System.currentTimeMillis();
        if (now - settingsLoadedAt > CACHE_MS) {
            Map<String, String> m = new HashMap<>();
            for (SiteSetting s : settingRepository.findAllSettings()) {
                if (s.getSettingKey() != null) {
                    m.put(s.getSettingKey(), s.getSettingValue() == null ? "" : s.getSettingValue());
                }
            }
            settingsCache = Collections.unmodifiableMap(m);
            settingsLoadedAt = now;
        }
        return settingsCache;
    }

    /** Settings safe to send to browsers. */
    public Map<String, String> publicSettings() {
        Map<String, String> m = new LinkedHashMap<>(allSettings());
        PRIVATE_SETTINGS.forEach(m::remove);
        return m;
    }

    public String setting(String key) {
        return allSettings().getOrDefault(key, "");
    }

    public String baseUrl() {
        return props.getBaseUrl();
    }

    /* ---------------- site & pages ---------------- */

    public SiteInfo site() {
        Map<String, String> s = publicSettings();
        return new SiteInfo(
            s,
            serviceRepository.findPublished().stream().map(x -> new NavItem(x.getSlug(), x.getTitle())).toList(),
            productRepository.findPublished().stream().map(x -> new NavItem(x.getSlug(), x.getName())).toList(),
            lastUpdated(),
            mediaUrl(s.get("hero_image")),
            Optional.ofNullable(mediaUrl(s.get("og_image"))).orElse(DEFAULT_OG_IMAGE)
        );
    }

    public HomeView home() {
        List<Product> featured = productRepository.findPublished().stream().filter(p -> Boolean.TRUE.equals(p.getFeatured())).limit(3).toList();
        return new HomeView(highlights(HighlightGroup.STRENGTH), services(), productViews(featured, false));
    }

    public AboutView about() {
        return new AboutView(highlights(HighlightGroup.STRENGTH), highlights(HighlightGroup.VALUE), highlights(HighlightGroup.WHY));
    }

    public List<ServiceView> services() {
        return serviceRepository.findPublished().stream().map(s -> serviceView(s, false)).toList();
    }

    public Optional<ServiceView> service(String slug) {
        return serviceRepository.findPublishedBySlug(slug).map(s -> serviceView(s, true));
    }

    public List<ProductView> products() {
        return productViews(productRepository.findPublished(), false);
    }

    public Optional<ProductView> product(String slug) {
        return productRepository.findPublishedBySlug(slug).map(p -> productViews(List.of(p), true).get(0));
    }

    public Optional<PageView> page(String slug) {
        Map<String, String> s = allSettings();
        return pageRepository
            .findPublishedBySlug(slug)
            .map(p ->
                new PageView(
                    p.getSlug(),
                    p.getTitle(),
                    MarkdownRenderer.replaceTokensPlain(p.getMetaDescription(), s),
                    MarkdownRenderer.render(p.getBody(), publicSettings(), baseUrl()),
                    p.getKind() == null ? "" : p.getKind().name(),
                    p.getUpdatedAt() == null ? "" : DATE.format(p.getUpdatedAt())
                )
            );
    }

    public SitemapView sitemap() {
        return new SitemapView(
            serviceRepository.findPublished().stream().map(x -> new NavItem(x.getSlug(), x.getTitle())).toList(),
            productRepository.findPublished().stream().map(x -> new NavItem(x.getSlug(), x.getName())).toList(),
            pageRepository.findPublished().stream().map(x -> new NavItem(x.getSlug(), x.getTitle())).toList()
        );
    }

    /** Simple case-insensitive search across published services, products and pages. */
    public List<SearchResult> search(String term) {
        String q = term == null ? "" : term.trim().toLowerCase(Locale.ROOT);
        if (q.length() < 2) {
            return List.of();
        }
        List<SearchResult> out = new ArrayList<>();
        Map<String, String> s = allSettings();
        String about = String.join(" ", s.getOrDefault("about_intro", ""), s.getOrDefault("vision", ""), s.getOrDefault("mission", ""));
        if (about.toLowerCase(Locale.ROOT).contains(q)) {
            out.add(new SearchResult("Page", "About Us", "/about", excerpt(s.getOrDefault("about_intro", ""), 160)));
        }
        for (ServiceOffering x : serviceRepository.findPublished()) {
            if (contains(q, x.getTitle(), x.getSummary(), x.getBody(), x.getOfferings())) {
                out.add(new SearchResult("Service", x.getTitle(), "/services/" + x.getSlug(), x.getSummary()));
            }
        }
        for (Product x : productRepository.findPublished()) {
            if (contains(q, x.getName(), x.getSummary(), x.getBody(), x.getFeatures(), x.getCategory(), x.getTagline())) {
                out.add(new SearchResult("Product", x.getName(), "/products/" + x.getSlug(), x.getSummary()));
            }
        }
        for (SitePage x : pageRepository.findPublished()) {
            if (contains(q, x.getTitle(), x.getBody())) {
                out.add(new SearchResult("Page", x.getTitle(), "/" + x.getSlug(), MarkdownRenderer.replaceTokensPlain(x.getMetaDescription(), s)));
            }
        }
        return out;
    }

    public String lastUpdated() {
        Instant max = Stream.of(
            settingRepository.lastUpdated(),
            serviceRepository.lastUpdated(),
            productRepository.lastUpdated(),
            pageRepository.lastUpdated()
        )
            .filter(Objects::nonNull)
            .max(Instant::compareTo)
            .orElse(null);
        return max == null ? "" : DATE.format(max);
    }

    /** Last-modified instants for the XML sitemap: path → instant (may be null). */
    public Map<String, Instant> sitemapEntries() {
        Map<String, Instant> m = new LinkedHashMap<>();
        for (String p : List.of("/", "/about", "/services", "/products", "/contact", "/sitemap")) {
            m.put(p, null);
        }
        serviceRepository.findPublished().forEach(x -> m.put("/services/" + x.getSlug(), x.getUpdatedAt()));
        productRepository.findPublished().forEach(x -> m.put("/products/" + x.getSlug(), x.getUpdatedAt()));
        pageRepository.findPublished().forEach(x -> m.put("/" + x.getSlug(), x.getUpdatedAt()));
        return m;
    }

    public boolean pageExists(String slug) {
        return pageRepository.findPublishedBySlug(slug).isPresent();
    }

    /* ---------------- mapping helpers ---------------- */

    private List<HighlightView> highlights(HighlightGroup g) {
        return highlightRepository.findPublished(g).stream().map((Highlight h) -> new HighlightView(h.getTitle(), nz(h.getBody()), icon(h.getIcon()))).toList();
    }

    private ServiceView serviceView(ServiceOffering s, boolean detail) {
        return new ServiceView(
            s.getSlug(),
            s.getTitle(),
            nz(s.getSummary()),
            icon(s.getIcon()),
            detail ? MarkdownRenderer.render(s.getBody(), publicSettings(), baseUrl()) : null,
            lines(s.getOfferings()),
            nz(s.getOfferingsTitle()).isBlank() ? "What we offer" : s.getOfferingsTitle(),
            nz(s.getMetaDescription()).isEmpty() ? nz(s.getSummary()) : s.getMetaDescription()
        );
    }

    private List<ProductView> productViews(List<Product> products, boolean detail) {
        if (products.isEmpty()) {
            return List.of();
        }
        Map<Long, List<ImageView>> images = imageRepository
            .findRefs(products.stream().map(Product::getId).toList())
            .stream()
            .collect(Collectors.groupingBy(ImageRef::productId, LinkedHashMap::new, Collectors.mapping(r -> new ImageView("/api/public/images/product/" + r.id(), nz(r.altText())), Collectors.toList())));
        return products
            .stream()
            .map(p ->
                new ProductView(
                    p.getId(),
                    p.getSlug(),
                    p.getName(),
                    nz(p.getTagline()),
                    nz(p.getCategory()),
                    nz(p.getSummary()),
                    icon(p.getIcon()),
                    detail ? MarkdownRenderer.render(p.getBody(), publicSettings(), baseUrl()) : null,
                    lines(p.getFeatures()),
                    lines(p.getBenefits()),
                    detail ? images.getOrDefault(p.getId(), List.of()) : images.getOrDefault(p.getId(), List.of()).stream().limit(1).toList(),
                    nz(p.getMetaDescription()).isEmpty() ? nz(p.getSummary()) : p.getMetaDescription()
                )
            )
            .toList();
    }

    static List<String> lines(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.replace("\r", "").split("\n")).map(String::trim).filter(l -> !l.isEmpty()).toList();
    }

    static String excerpt(String text, int len) {
        String t = nz(text).replaceAll("\\s+", " ").trim();
        return t.length() > len ? t.substring(0, len - 1).trim() + "…" : t;
    }

    private static boolean contains(String q, String... fields) {
        for (String f : fields) {
            if (f != null && f.toLowerCase(Locale.ROOT).contains(q)) {
                return true;
            }
        }
        return false;
    }

    private static String mediaUrl(String id) {
        if (id == null || id.isBlank() || !id.trim().matches("\\d{1,18}")) {
            return null;
        }
        return "/api/public/images/media/" + id.trim();
    }

    private static String icon(String i) {
        return i == null || i.isBlank() ? "check" : i;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
