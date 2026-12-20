package com.rivya.web.service.publicsite;

import static com.rivya.web.service.publicsite.MarkdownRenderer.escape;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.service.publicsite.PublicDtos.AboutView;
import com.rivya.web.service.publicsite.PublicDtos.HighlightView;
import com.rivya.web.service.publicsite.PublicDtos.HomeView;
import com.rivya.web.service.publicsite.PublicDtos.NavItem;
import com.rivya.web.service.publicsite.PublicDtos.PageView;
import com.rivya.web.service.publicsite.PublicDtos.ProductView;
import com.rivya.web.service.publicsite.PublicDtos.SearchResult;
import com.rivya.web.service.publicsite.PublicDtos.ServiceView;
import com.rivya.web.service.publicsite.PublicDtos.SiteInfo;
import com.rivya.web.service.publicsite.PublicDtos.SitemapView;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Server pre-rendering for SEO. For each public URL it returns the React app's index.html with:
 * the page title, meta description, canonical link, Open Graph and JSON-LD tags in the head;
 * the page content as plain semantic HTML inside #root (what search engines index);
 * and the page data as JSON so React can take over without fetching it again.
 */
@Service
public class SeoPageRenderer {

    public record Rendered(int status, String html) {}

    private record Page(int status, String kind, String title, String description, Object data, String bodyHtml, boolean noindex, String ogImage) {}

    private static final Pattern TITLE = Pattern.compile("<title>.*?</title>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern DESC = Pattern.compile("<meta\\s+name=\"description\"[^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern SLUG = Pattern.compile("[a-z0-9-]{1,120}");
    private static final String FALLBACK_TEMPLATE =
        "<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
        "<title>Rivya</title></head><body><div id=\"root\"></div></body></html>";

    private final PublicContentService content;
    private final ObjectMapper mapper;
    private volatile String template;

    public SeoPageRenderer(PublicContentService content, ObjectMapper mapper) {
        this.content = content;
        this.mapper = mapper;
    }

    /** The React app shell (static/index.html) unchanged, for CMS routes. */
    public String spaShell() {
        return template();
    }

    public Rendered render(String rawPath, String query) {
        String path = PublicRoutes.normalise(rawPath);
        SiteInfo site = content.site();
        Map<String, String> s = site.settings();
        Page page = resolve(path, query, site);

        String company = s.getOrDefault("company_name", "Rivya Info Solutions LLP");
        String fullTitle = page.title() == null || page.title().isEmpty() ? company + " | " + s.getOrDefault("tagline", "") : page.title() + " | " + company;
        String desc = page.description() == null || page.description().isBlank() ? s.getOrDefault("seo_description", "") : page.description();
        String canonical = content.baseUrl() + ("/".equals(path) ? "/" : path);
        String og = page.ogImage() != null ? page.ogImage() : site.ogImageUrl();
        String ogAbs = og.startsWith("http") ? og : content.baseUrl() + og;

        StringBuilder head = new StringBuilder();
        head.append("<meta name=\"description\" content=\"").append(escape(desc)).append("\">");
        if (page.noindex()) {
            head.append("<meta name=\"robots\" content=\"noindex\">");
        }
        head.append("<link rel=\"canonical\" href=\"").append(escape(canonical)).append("\">");
        head.append("<meta property=\"og:type\" content=\"website\">");
        head.append("<meta property=\"og:site_name\" content=\"").append(escape(company)).append("\">");
        head.append("<meta property=\"og:title\" content=\"").append(escape(fullTitle)).append("\">");
        head.append("<meta property=\"og:description\" content=\"").append(escape(desc)).append("\">");
        head.append("<meta property=\"og:url\" content=\"").append(escape(canonical)).append("\">");
        head.append("<meta property=\"og:image\" content=\"").append(escape(ogAbs)).append("\">");
        head.append("<meta name=\"twitter:card\" content=\"summary_large_image\">");
        head.append("<meta name=\"theme-color\" content=\"#142B4A\">");
        head.append("<link rel=\"icon\" href=\"/content/public-site/img/favicon-64.png\" type=\"image/png\">");
        head.append("<link rel=\"stylesheet\" href=\"/content/public-site/site.css\">");
        head.append("<script type=\"application/ld+json\">").append(jsonForScript(organisation(s))).append("</script>");

        Map<String, Object> initial = new LinkedHashMap<>();
        initial.put("path", path);
        initial.put("query", query == null ? "" : query);
        initial.put("status", page.status());
        initial.put("kind", page.kind());
        initial.put("site", site);
        initial.put("data", page.data());

        String html = template();
        html = TITLE.matcher(html).replaceFirst(Matcher.quoteReplacement("<title>" + escape(fullTitle) + "</title>"));
        html = DESC.matcher(html).replaceAll("");
        html = html.replaceFirst("(?i)</head>", Matcher.quoteReplacement(head + "</head>"));
        html = replaceRoot(html, shell(site, page.bodyHtml(), page.kind()));
        html = html.replaceFirst(
            "(?i)</body>",
            Matcher.quoteReplacement("<script type=\"application/json\" id=\"rivya-initial\">" + jsonForScript(initial) + "</script></body>")
        );
        return new Rendered(page.status(), html);
    }

    /* ---------------- routing ---------------- */

    private Page resolve(String path, String query, SiteInfo site) {
        Map<String, String> s = site.settings();
        if ("/".equals(path)) {
            HomeView v = content.home();
            return new Page(200, "home", "", s.get("seo_description"), v, home(s, v), false, null);
        }
        if ("/about".equals(path)) {
            AboutView v = content.about();
            return new Page(200, "about", "About Us", PublicContentService.excerpt(val(s, "about_lead", s.getOrDefault("about_intro", "")), 160), v, about(s, v), false, null);
        }
        if ("/services".equals(path)) {
            List<ServiceView> v = content.services();
            return new Page(200, "services", "Services", val(s, "services_page_lead", "IT consultancy, software development, cloud, ITeS and support services."), v, services(s, v), false, null);
        }
        if (path.startsWith("/services/")) {
            String slug = path.substring(10);
            Optional<ServiceView> v = SLUG.matcher(slug).matches() ? content.service(slug) : Optional.empty();
            if (v.isPresent()) {
                return new Page(200, "service", v.get().title(), v.get().metaDescription(), v.get(), service(v.get()), false, null);
            }
        }
        if ("/products".equals(path)) {
            List<ProductView> v = content.products();
            return new Page(200, "products", "Products", val(s, "products_page_lead", "Software products and technology solutions."), v, products(s, v), false, null);
        }
        if (path.startsWith("/products/")) {
            String slug = path.substring(10);
            Optional<ProductView> v = SLUG.matcher(slug).matches() ? content.product(slug) : Optional.empty();
            if (v.isPresent()) {
                ProductView p = v.get();
                String og = p.images().isEmpty() ? null : p.images().get(0).url();
                return new Page(200, "product", p.name(), p.metaDescription(), p, product(p), false, og);
            }
        }
        if ("/contact".equals(path)) {
            return new Page(200, "contact", "Contact Us", val(s, "contact_text", "Contact us for IT consultancy, software, cloud and support services."), null, contact(s), false, null);
        }
        if ("/search".equals(path)) {
            String q = param(query, "q");
            List<SearchResult> r = content.search(q);
            return new Page(200, "search", "Search", "", Map.of("q", q, "results", r), search(q, r), !q.isEmpty(), null);
        }
        if ("/sitemap".equals(path)) {
            SitemapView v = content.sitemap();
            return new Page(200, "sitemap", "Sitemap", "All pages on this website.", v, sitemap(v), false, null);
        }
        if ("/thank-you".equals(path)) {
            return new Page(200, "thanks", "Thank you", "", null, hero("Thank you", "") + "<div class=\"container\"><div class=\"prose page-prose\"><p class=\"lead-text\">We have received your enquiry, and a member of our team will get back to you shortly.</p></div></div>", true, null);
        }
        String seg = PublicRoutes.firstSegment(path);
        if (path.equals("/" + seg) && SLUG.matcher(seg).matches()) {
            Optional<PageView> pv = content.page(seg);
            if (pv.isPresent()) {
                PageView p = pv.get();
                return new Page(200, "page", p.title(), p.metaDescription(), p, hero(p.title(), "") + "<div class=\"container\"><div class=\"prose page-prose\"><p class=\"page-meta\">Last updated: " + escape(p.updatedAt()) + "</p>" + p.bodyHtml() + "</div></div>", false, null);
            }
        }
        return new Page(404, "notfound", "Page not found", "", null, hero("Page not found", "The page you asked for does not exist or has moved.") + "<div class=\"container\"><div class=\"prose page-prose\"><p><a href=\"/\">Go to the home page</a> or <a href=\"/sitemap\">browse the sitemap</a>.</p></div></div>", true, null);
    }

    /* ---------------- markup (simplified; React re-renders with full styling) ---------------- */

    private String shell(SiteInfo site, String body, String kind) {
        Map<String, String> s = site.settings();
        StringBuilder b = new StringBuilder("<div class=\"ssr\">");
        b.append("<a class=\"skip-ssr\" href=\"#main-content\">Skip to main content</a>");
        b.append("<header class=\"site-header\"><div class=\"container header-inner\"><a class=\"brand\" href=\"/\"><img src=\"/content/public-site/img/logo.png\" alt=\"\" width=\"44\" height=\"42\"><span class=\"brand-text\"><span class=\"brand-name\">")
            .append(escape(s.getOrDefault("brand_short", "Rivya")))
            .append("</span><span class=\"brand-sub\">").append(escape(brandSub(s))).append("</span></span></a>");
        b.append("<nav class=\"primary-nav\" aria-label=\"Main\"><ul class=\"nav-list\">")
            .append(li("/", "Home")).append(li("/about", "About Us")).append(li("/services", "Services")).append(li("/products", "Products"))
            .append(li("/contact", "Contact")).append("<li><a class=\"nav-cta\" href=\"/contact\">Get a Quote</a></li></ul></nav></div></header>");
        b.append("<main id=\"main-content\">").append(body).append("</main>");
        b.append("<footer class=\"site-footer\"><div class=\"container\"><div class=\"footer-main\"><div class=\"footer-brand-col\"><p class=\"footer-brand\">")
            .append(escape(s.getOrDefault("company_name", ""))).append("</p><p class=\"footer-tagline\">").append(escape(s.getOrDefault("tagline", "")))
            .append("</p><address>").append(escape(s.getOrDefault("address", ""))).append("<br>").append(escape(s.getOrDefault("phone", ""))).append("<br>").append(escape(s.getOrDefault("email", "")))
            .append("</address></div><nav class=\"footer-col\" aria-label=\"Services\"><ul>");
        for (NavItem n : site.services()) {
            b.append(li("/services/" + n.slug(), n.title()));
        }
        b.append("</ul></nav><nav class=\"footer-col\" aria-label=\"Policies\"><ul>")
            .append(li("/privacy-policy", "Privacy Policy")).append(li("/terms-and-conditions", "Terms & Conditions")).append(li("/cookie-policy", "Cookie Policy"))
            .append(li("/copyright-policy", "Copyright Policy")).append(li("/hyperlinking-policy", "Hyperlinking Policy")).append(li("/disclaimer", "Disclaimer"))
            .append(li("/accessibility-statement", "Accessibility")).append(li("/help", "Help")).append(li("/sitemap", "Sitemap"))
            .append("</ul></nav></div><div class=\"footer-bottom\"><span>&copy; ").append(java.time.Year.now().getValue()).append(' ').append(escape(s.getOrDefault("company_name", "")))
            .append(". All rights reserved.").append(real(s.get("llpin")) ? " LLPIN: " + escape(s.get("llpin")) : "").append(real(s.get("gstin")) ? " GSTIN: " + escape(s.get("gstin")) : "").append("</span><span>Last updated: ").append(escape(site.lastUpdated())).append("</span></div></div></footer></div>");
        return b.toString();
    }

    private String home(Map<String, String> s, HomeView v) {
        StringBuilder b = new StringBuilder("<section class=\"hero\"><img class=\"hero-bg\" src=\"").append(HERO_IMAGE)
            .append("\" alt=\"\" width=\"1920\" height=\"1088\"><div class=\"hero-overlay\"></div><div class=\"container hero-inner\">");
        b.append("<p class=\"eyebrow eyebrow-pill\">").append(escape(s.getOrDefault("hero_kicker", ""))).append("</p>");
        b.append("<h1>").append(escape(s.getOrDefault("hero_title", ""))).append("</h1>");
        b.append("<p class=\"hero-tagline\">").append(escape(s.getOrDefault("tagline", ""))).append("</p>");
        b.append("<p class=\"hero-lead\">").append(escape(s.getOrDefault("hero_text", ""))).append("</p>");
        b.append("<div class=\"btn-row\"><a class=\"btn btn-gradient\" href=\"/contact\">").append(escape(val(s, "hero_button", "Talk to an expert")))
            .append("</a><a class=\"btn btn-glass\" href=\"/services\">").append(escape(val(s, "hero_button_2", "Explore services"))).append("</a></div></div></section>");
        StringBuilder st = new StringBuilder();
        for (int n = 1; n <= 4; n++) {
            if (real(s.get("stat_" + n + "_value"))) {
                st.append("<li><span class=\"stat-num\">").append(escape(s.get("stat_" + n + "_value"))).append("</span><span class=\"stat-label\">")
                    .append(escape(s.getOrDefault("stat_" + n + "_label", ""))).append("</span></li>");
            }
        }
        if (st.length() > 0) {
            b.append("<section class=\"stats-wrap\" aria-label=\"Company facts\"><div class=\"container\"><ul class=\"stats-card\">").append(st).append("</ul></div></section>");
        }
        b.append("<section class=\"section\"><div class=\"container split\"><div class=\"split-media\"><img src=\"").append(ABOUT_IMAGE)
            .append("\" alt=\"Rivya consulting team planning a client project roadmap\" width=\"1536\" height=\"1024\"></div><div><p class=\"eyebrow\">")
            .append(escape(val(s, "intro_kicker", "Who we are"))).append("</p><h2 class=\"section-title\">").append(escape(s.getOrDefault("intro_title", "")))
            .append("</h2><p class=\"lead-text\">").append(escape(s.getOrDefault("intro_text", ""))).append("</p>").append(miniList(v.strengths()))
            .append("<p><a class=\"text-link\" href=\"/about\">More about Rivya</a></p></div></div></section>");
        b.append("<section class=\"section section-surface\"><div class=\"container\">")
            .append(head(val(s, "services_kicker", "What we do"), val(s, "services_title", "Our services"), s.getOrDefault("services_lead", ""), true))
            .append(serviceCards(v.services())).append("</div></section>");
        if (!v.featuredProducts().isEmpty()) {
            b.append("<section class=\"section\"><div class=\"container\">")
                .append(head(val(s, "products_kicker", "Our products"), val(s, "products_title", "Our products"), s.getOrDefault("products_lead", ""), false))
                .append(productCards(v.featuredProducts())).append("</div></section>");
        }
        StringBuilder sv = new StringBuilder();
        for (int n = 1; n <= 3; n++) {
            if (real(s.get("serve_" + n + "_title"))) {
                sv.append("<li class=\"serve-card\"><span class=\"serve-num\">0").append(n).append("</span><h3>").append(escape(s.get("serve_" + n + "_title")))
                    .append("</h3><p>").append(escape(s.getOrDefault("serve_" + n + "_text", ""))).append("</p></li>");
            }
        }
        if (sv.length() > 0) {
            b.append("<section class=\"section section-navy\"><div class=\"container\">").append(head(val(s, "serve_kicker", "Who we serve"), val(s, "serve_title", "Who we serve"), "", true))
                .append("<ul class=\"serve-grid\">").append(sv).append("</ul></div></section>");
        }
        return b.append(cta(s)).toString();
    }

    private String about(Map<String, String> s, AboutView v) {
        return pageHero(s, "about", "About Us", "About us", val(s, "about_lead", s.getOrDefault("tagline", ""))) +
            "<section class=\"section\"><div class=\"container split\"><div><p class=\"eyebrow\">" + escape(val(s, "about_story_kicker", "Our story")) + "</p><h2 class=\"section-title\">" +
            escape(val(s, "about_story_title", "Who we are")) + "</h2><p class=\"lead-text\">" + escape(s.getOrDefault("about_intro", "")) + "</p><p>" + escape(s.getOrDefault("about_background", "")) +
            "</p></div><div class=\"split-media\"><img src=\"" + ABOUT_IMAGE + "\" alt=\"Rivya leadership team in a planning session\" width=\"1536\" height=\"1024\"></div></div></section>" +
            "<section class=\"section section-surface\"><div class=\"container vm-grid\"><article class=\"vm-card\"><h2>Our Vision</h2><p>" + escape(s.getOrDefault("vision", "")) +
            "</p></article><article class=\"vm-card vm-card-dark\"><h2>Our Mission</h2><p>" + escape(s.getOrDefault("mission", "")) + "</p></article></div></section>" +
            "<section class=\"section\"><div class=\"container\">" + head(val(s, "values_kicker", "Core values"), val(s, "values_title", "Core values"), s.getOrDefault("values_lead", ""), true) + highlights(v.values()) + "</div></section>" +
            "<section class=\"section section-navy\"><div class=\"container\">" + head(val(s, "why_kicker", "Why choose Rivya"), val(s, "why_title", "Why choose Rivya"), "", true) + highlights(v.whys()) + "</div></section>" + cta(s);
    }

    private String services(Map<String, String> s, List<ServiceView> v) {
        StringBuilder b = new StringBuilder(pageHero(s, "services_page", "Services", "Our services", s.getOrDefault("services_page_lead", "")));
        b.append("<section class=\"section\"><div class=\"container\"><ol class=\"svc-blocks\">");
        for (ServiceView x : v) {
            b.append("<li id=\"").append(escape(x.slug())).append("\" class=\"svc-block\"><div class=\"svc-block-main\"><h2><a href=\"/services/").append(escape(x.slug())).append("\">")
                .append(escape(x.title())).append("</a></h2><div class=\"svc-block-text\">").append(x.bodyHtml() == null || x.bodyHtml().isEmpty() ? "<p>" + escape(x.summary()) + "</p>" : x.bodyHtml())
                .append("</div></div><div class=\"svc-block-list\">").append(list(x.offerings(), "tick-list")).append("</div></li>");
        }
        b.append("</ol></div></section>");
        StringBuilder st = new StringBuilder();
        for (int n = 1; n <= 4; n++) {
            if (real(s.get("process_" + n + "_title"))) {
                st.append("<li class=\"process-step\"><span class=\"process-num\">").append(n).append("</span><h3>").append(escape(s.get("process_" + n + "_title")))
                    .append("</h3><p>").append(escape(s.getOrDefault("process_" + n + "_text", ""))).append("</p></li>");
            }
        }
        if (st.length() > 0) {
            b.append("<section class=\"section section-surface\"><div class=\"container\">").append(head(val(s, "process_kicker", "How we work"), val(s, "process_title", "How we work"), "", true))
                .append("<ol class=\"process\">").append(st).append("</ol></div></section>");
        }
        return b.append(cta(s)).toString();
    }

    private String service(ServiceView v) {
        StringBuilder b = new StringBuilder(hero(v.title(), v.summary()));
        b.append("<section class=\"section\"><div class=\"container\"><div class=\"prose\">").append(v.bodyHtml());
        if (!v.offerings().isEmpty()) {
            b.append("<h2>").append(escape(v.offeringsTitle())).append("</h2>").append(list(v.offerings(), "tick-list"));
        }
        return b.append("<p><a class=\"btn btn-primary\" href=\"/contact\">Send an enquiry</a></p></div></div></section>").toString();
    }

    private String products(Map<String, String> s, List<ProductView> v) {
        return pageHero(s, "products_page", "Products", "Our products", s.getOrDefault("products_page_lead", "")) + "<section class=\"section\"><div class=\"container\">" + productCards(v) + "</div></section>" + cta(s);
    }

    private String product(ProductView p) {
        StringBuilder b = new StringBuilder(hero(p.name(), p.tagline()));
        b.append("<section class=\"section\"><div class=\"container\"><div class=\"prose\">");
        if (!p.images().isEmpty()) {
            b.append("<figure class=\"gallery-main\"><img src=\"").append(escape(p.images().get(0).url())).append("\" alt=\"").append(escape(p.images().get(0).alt())).append("\" width=\"960\" height=\"600\"></figure>");
        }
        b.append("<h2>Overview</h2><p class=\"lead-text\">").append(escape(p.summary())).append("</p>").append(p.bodyHtml());
        if (!p.features().isEmpty()) b.append("<h2>Key features</h2>").append(list(p.features(), "tick-list"));
        if (!p.benefits().isEmpty()) b.append("<h2>Benefits</h2>").append(list(p.benefits().stream().map(x -> x.replace(" | ", ": ")).toList(), "tick-list"));
        return b.append("<p><a class=\"btn btn-primary\" href=\"/contact\">Request a demo</a></p></div></div></section>").toString();
    }

    private String contact(Map<String, String> s) {
        return pageHero(s, "contact", "Contact Us", "Contact us", s.getOrDefault("contact_text", "")) +
            "<section class=\"section\"><div class=\"container\"><h2 class=\"section-title-sm\">Reach us directly</h2><p><strong>Office:</strong> " + escape(s.getOrDefault("address", "")) +
            "</p><p><strong>Phone:</strong> " + escape(s.getOrDefault("phone", "")) + "</p><p><strong>Email:</strong> " + escape(s.getOrDefault("email", "")) +
            "</p><p><strong>Business hours:</strong> " + escape(s.getOrDefault("business_hours", "")) + "</p><noscript><p>Our enquiry form needs JavaScript. Please email or call us instead.</p></noscript></div></section>";
    }

    private String search(String q, List<SearchResult> r) {
        StringBuilder b = new StringBuilder(hero("Search", ""));
        b.append("<div class=\"container\"><div class=\"prose page-prose\"><form class=\"search-form\" role=\"search\" action=\"/search\" method=\"get\"><label for=\"ssr-q\" class=\"visually-hidden\">Search this website</label><input id=\"ssr-q\" name=\"q\" type=\"search\" value=\"")
            .append(escape(q)).append("\"><button type=\"submit\" class=\"btn btn-primary\">Search</button></form>");
        if (!q.isEmpty()) {
            b.append("<p>").append(r.size()).append(r.size() == 1 ? " result" : " results").append(" for “").append(escape(q)).append("”.</p><ul class=\"search-results\">");
            for (SearchResult x : r) {
                b.append("<li><a href=\"").append(escape(x.url())).append("\">").append(escape(x.title())).append("</a><p>").append(escape(x.text())).append("</p></li>");
            }
            b.append("</ul>");
        }
        return b.append("</div></div>").toString();
    }

    private String sitemap(SitemapView v) {
        StringBuilder b = new StringBuilder(hero("Sitemap", ""));
        b.append("<div class=\"container\"><div class=\"prose page-prose\"><h2>Main pages</h2><ul>")
            .append(li("/", "Home")).append(li("/about", "About Us")).append(li("/services", "Services")).append(li("/products", "Products")).append(li("/contact", "Contact Us")).append("</ul><h2>Services</h2><ul>");
        v.services().forEach(n -> b.append(li("/services/" + n.slug(), n.title())));
        b.append("</ul><h2>Products</h2><ul>");
        v.products().forEach(n -> b.append(li("/products/" + n.slug(), n.title())));
        b.append("</ul><h2>Policies and help</h2><ul>");
        v.pages().forEach(n -> b.append(li("/" + n.slug(), n.title())));
        return b.append("</ul></div></div>").toString();
    }

    private static String hero(String title, String lead) {
        return "<section class=\"page-hero\"><div class=\"container\"><h1>" + escape(title) + "</h1>" + (lead == null || lead.isEmpty() ? "" : "<p class=\"page-lead\">" + escape(lead) + "</p>") + "</div></section>";
    }

    private static String highlights(List<HighlightView> list) {
        StringBuilder b = new StringBuilder("<ul class=\"strength-grid\">");
        list.forEach(h -> b.append("<li class=\"strength\"><h3>").append(escape(h.title())).append("</h3>").append(h.body() == null || h.body().isBlank() ? "" : "<p>" + escape(h.body()) + "</p>").append("</li>"));
        return b.append("</ul>").toString();
    }

    private static String serviceCards(List<ServiceView> list) {
        StringBuilder b = new StringBuilder("<ul class=\"svc-grid\">");
        list.forEach(x -> b.append("<li class=\"card svc-card\"><h3><a href=\"/services/").append(escape(x.slug())).append("\">").append(escape(x.title())).append("</a></h3><p>").append(escape(x.summary())).append("</p></li>"));
        return b.append("</ul>").toString();
    }

    private static String productCards(List<ProductView> list) {
        StringBuilder b = new StringBuilder("<ul class=\"prod-grid\">");
        list.forEach(x -> b.append("<li class=\"card prod-card\">")
            .append(x.images().isEmpty() ? "" : "<div class=\"prod-shot\"><img src=\"" + escape(x.images().get(0).url()) + "\" alt=\"" + escape(x.images().get(0).alt()) + "\" width=\"800\" height=\"504\"></div>")
            .append("<div class=\"prod-body\"><span class=\"prod-cat\">").append(escape(x.category())).append("</span><h3><a href=\"/products/").append(escape(x.slug())).append("\">")
            .append(escape(x.name())).append("</a></h3><p>").append(escape(x.tagline() == null || x.tagline().isEmpty() ? x.summary() : x.tagline())).append("</p></div></li>"));
        return b.append("</ul>").toString();
    }

    private static String list(List<String> items, String cls) {
        StringBuilder b = new StringBuilder("<ul class=\"").append(cls).append("\">");
        items.forEach(i -> b.append("<li>").append(escape(i)).append("</li>"));
        return b.append("</ul>").toString();
    }

    private static String li(String href, String label) {
        return "<li><a href=\"" + escape(href) + "\">" + escape(label) + "</a></li>";
    }

    static final String HERO_IMAGE = "/content/public-site/img/hero-office.jpg";
    static final String ABOUT_IMAGE = "/content/public-site/img/about-team.jpg";

    /** Setting value, or the fallback when it is missing or blank. */
    private static String val(Map<String, String> s, String key, String fallback) {
        String v = s.get(key);
        return v == null || v.isBlank() ? fallback : v;
    }

    private static String head(String eyebrow, String title, String lead, boolean center) {
        return "<div class=\"sec-head" + (center ? " sec-head-center" : "") + "\"><div><p class=\"eyebrow\">" + escape(eyebrow) + "</p><h2 class=\"section-title\">" + escape(title) + "</h2>" +
            (lead == null || lead.isBlank() ? "" : "<p class=\"section-lead\">" + escape(lead) + "</p>") + "</div></div>";
    }

    private static String pageHero(Map<String, String> s, String prefix, String fallbackTitle, String fallbackKicker, String lead) {
        String kickerKey = "about".equals(prefix) ? "about_kicker" : prefix + "_kicker";
        return "<section class=\"page-hero\"><div class=\"container\"><p class=\"eyebrow eyebrow-pill\">" + escape(val(s, kickerKey, fallbackKicker)) + "</p><h1>" +
            escape(val(s, prefix + "_title", fallbackTitle)) + "</h1>" + (lead == null || lead.isBlank() ? "" : "<p class=\"page-lead\">" + escape(lead) + "</p>") + "</div></section>";
    }

    private static String miniList(List<HighlightView> list) {
        StringBuilder b = new StringBuilder("<ul class=\"mini-grid\">");
        list.forEach(h -> b.append("<li class=\"mini\"><div><h3>").append(escape(h.title())).append("</h3>").append(h.body() == null || h.body().isBlank() ? "" : "<p>" + escape(h.body()) + "</p>").append("</div></li>"));
        return b.append("</ul>").toString();
    }

    private static String cta(Map<String, String> s) {
        return "<section class=\"cta-wrap\"><div class=\"container\"><div class=\"cta-box\"><div><h2>" + escape(val(s, "cta_title", "Let's build something dependable together.")) + "</h2><p>" +
            escape(s.getOrDefault("cta_text", "")) + "</p></div><div class=\"btn-row\"><a class=\"btn btn-gradient\" href=\"/contact\">" + escape(val(s, "cta_button", "Start a conversation")) + "</a></div></div></div></section>";
    }

    /* ---------------- helpers ---------------- */

    private Map<String, Object> organisation(Map<String, String> s) {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("@context", "https://schema.org");
        o.put("@type", "Organization");
        o.put("name", s.getOrDefault("company_name", ""));
        o.put("url", content.baseUrl() + "/");
        o.put("logo", content.baseUrl() + "/content/public-site/img/logo.png");
        o.put("slogan", s.getOrDefault("tagline", ""));
        putIfReal(o, "email", s.get("email"));
        putIfReal(o, "telephone", s.get("phone"));
        putIfReal(o, "address", s.get("address"));
        List<String> same = java.util.stream.Stream.of("social_linkedin", "social_x", "social_facebook", "social_instagram", "social_youtube")
            .map(k -> s.getOrDefault(k, ""))
            .filter(v -> v.startsWith("https://"))
            .toList();
        if (!same.isEmpty()) o.put("sameAs", same);
        return o;
    }

    /** "Info Solutions LLP" from company "Rivya Info Solutions LLP" and brand "Rivya". */
    static String brandSub(Map<String, String> s) {
        String company = s.getOrDefault("company_name", "").trim();
        String brand = s.getOrDefault("brand_short", "").trim();
        return !brand.isEmpty() && company.startsWith(brand) ? company.substring(brand.length()).trim() : "";
    }

    private static boolean real(String v) {
        return v != null && !v.isBlank();
    }

    private static void putIfReal(Map<String, Object> o, String k, String v) {
        if (v != null && !v.isBlank() && !v.trim().startsWith("[")) {
            o.put(k, v);
        }
    }

    /** JSON safe to place inside a script element. */
    String jsonForScript(Object o) {
        try {
            return mapper
                .writeValueAsString(o)
                .replace("<", "\\u003c")
                .replace(">", "\\u003e")
                .replace("&", "\\u0026")
                .replace(" ", "\\u2028")
                .replace(" ", "\\u2029");
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    static String param(String query, String name) {
        if (query == null) return "";
        for (String part : query.split("&")) {
            int eq = part.indexOf('=');
            String k = eq < 0 ? part : part.substring(0, eq);
            if (k.equals(name)) {
                String v = eq < 0 ? "" : part.substring(eq + 1);
                try {
                    v = java.net.URLDecoder.decode(v, StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ignored) {
                    return "";
                }
                v = v.trim();
                return v.length() > 80 ? v.substring(0, 80) : v;
            }
        }
        return "";
    }

    /** Replaces the children of &lt;div id="root"&gt; with the given markup. */
    static String replaceRoot(String html, String inner) {
        int start = html.indexOf("<div id=\"root\"");
        if (start < 0) {
            int body = html.toLowerCase(java.util.Locale.ROOT).indexOf("<body");
            if (body < 0) {
                return html;
            }
            int bodyEnd = html.indexOf('>', body) + 1;
            return html.substring(0, bodyEnd) + "<div id=\"root\">" + inner + "</div>" + html.substring(bodyEnd);
        }
        int openEnd = html.indexOf('>', start) + 1;
        int depth = 1;
        int i = openEnd;
        Pattern tag = Pattern.compile("<(/?)div\\b", Pattern.CASE_INSENSITIVE);
        Matcher m = tag.matcher(html);
        int close = -1;
        while (m.find(i)) {
            depth += m.group(1).isEmpty() ? 1 : -1;
            i = m.end();
            if (depth == 0) {
                close = m.start();
                break;
            }
        }
        if (close < 0) {
            return html;
        }
        return html.substring(0, openEnd) + inner + html.substring(close);
    }

    private String template() {
        String t = template;
        if (t == null) {
            Resource r = new ClassPathResource("static/index.html");
            if (r.exists()) {
                try (InputStream in = r.getInputStream()) {
                    t = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    t = FALLBACK_TEMPLATE;
                }
            } else {
                t = FALLBACK_TEMPLATE;
            }
            template = t;
        }
        return t;
    }
}
