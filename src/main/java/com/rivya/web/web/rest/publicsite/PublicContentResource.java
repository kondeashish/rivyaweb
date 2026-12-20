package com.rivya.web.web.rest.publicsite;

import com.rivya.web.service.publicsite.FormTokenService;
import com.rivya.web.service.publicsite.PublicContentService;
import com.rivya.web.service.publicsite.PublicDtos.AboutView;
import com.rivya.web.service.publicsite.PublicDtos.FormToken;
import com.rivya.web.service.publicsite.PublicDtos.HomeView;
import com.rivya.web.service.publicsite.PublicDtos.PageView;
import com.rivya.web.service.publicsite.PublicDtos.ProductView;
import com.rivya.web.service.publicsite.PublicDtos.SearchResult;
import com.rivya.web.service.publicsite.PublicDtos.ServiceView;
import com.rivya.web.service.publicsite.PublicDtos.SiteInfo;
import com.rivya.web.service.publicsite.PublicDtos.SitemapView;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Anonymous, read-only API used by the public React website. Only published content is returned. */
@RestController
@RequestMapping("/api/public")
public class PublicContentResource {

    private static final CacheControl SHORT = CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic();

    private final PublicContentService content;
    private final FormTokenService tokens;

    public PublicContentResource(PublicContentService content, FormTokenService tokens) {
        this.content = content;
        this.tokens = tokens;
    }

    @GetMapping("/site")
    public ResponseEntity<SiteInfo> site() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.site());
    }

    @GetMapping("/home")
    public ResponseEntity<HomeView> home() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.home());
    }

    @GetMapping("/about")
    public ResponseEntity<AboutView> about() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.about());
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceView>> services() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.services());
    }

    @GetMapping("/services/{slug}")
    public ResponseEntity<ServiceView> service(@PathVariable("slug") String slug) {
        return content.service(slug).map(v -> ResponseEntity.ok().cacheControl(SHORT).body(v)).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductView>> products() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.products());
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductView> product(@PathVariable("slug") String slug) {
        return content.product(slug).map(v -> ResponseEntity.ok().cacheControl(SHORT).body(v)).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pages/{slug}")
    public ResponseEntity<PageView> page(@PathVariable("slug") String slug) {
        return content.page(slug).map(v -> ResponseEntity.ok().cacheControl(SHORT).body(v)).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sitemap")
    public ResponseEntity<SitemapView> sitemap() {
        return ResponseEntity.ok().cacheControl(SHORT).body(content.sitemap());
    }

    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam(name = "q", defaultValue = "") String q) {
        return content.search(q.length() > 80 ? q.substring(0, 80) : q);
    }

    /** Fresh signed token for the enquiry form. */
    @GetMapping("/form-token")
    public ResponseEntity<FormToken> formToken() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new FormToken(tokens.issue()));
    }
}
