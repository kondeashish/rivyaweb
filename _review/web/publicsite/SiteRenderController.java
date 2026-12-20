package com.rivya.web.web.publicsite;

import com.rivya.web.service.publicsite.PublicRoutes;
import com.rivya.web.service.publicsite.SeoPageRenderer;
import com.rivya.web.service.publicsite.SeoPageRenderer.Rendered;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Target of SpaWebFilter's forward. Public website URLs are pre-rendered for search engines;
 * CMS URLs (see PublicRoutes.CMS_SEGMENTS) receive the plain React shell as before.
 */
@Controller
public class SiteRenderController {

    public static final String RENDER_PATH = "/__render";

    private final SeoPageRenderer renderer;

    public SiteRenderController(SeoPageRenderer renderer) {
        this.renderer = renderer;
    }

    @GetMapping(value = RENDER_PATH, produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<String> render(HttpServletRequest request) {
        Object fwdUri = request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI);
        Object fwdQuery = request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING);
        String ctx = request.getContextPath() == null ? "" : request.getContextPath();
        String path = fwdUri == null ? "/" : fwdUri.toString().substring(Math.min(ctx.length(), fwdUri.toString().length()));
        if (PublicRoutes.isCms(path)) {
            return ResponseEntity.ok().cacheControl(CacheControl.noCache()).contentType(MediaType.TEXT_HTML).body(renderer.spaShell());
        }
        Rendered r = renderer.render(path, fwdQuery == null ? null : fwdQuery.toString());
        return ResponseEntity.status(r.status()).cacheControl(CacheControl.noCache()).contentType(new MediaType("text", "html", java.nio.charset.StandardCharsets.UTF_8)).body(r.html());
    }
}
