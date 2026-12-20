package com.rivya.web.web.rest.publicsite;

import com.rivya.web.repository.publicsite.PublicMediaRepository;
import com.rivya.web.repository.publicsite.PublicProductImageRepository;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves images stored in the database (product screenshots and media assets).
 * Only raster image types are served inline; anything else is sent as a download, so an uploaded
 * file can never run scripts in the visitor's browser.
 */
@RestController
@RequestMapping("/api/public/images")
public class PublicImageResource {

    private static final Set<String> INLINE = Set.of("image/png", "image/jpeg", "image/webp", "image/gif");
    private static final CacheControl CACHE = CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic();

    private final PublicProductImageRepository productImages;
    private final PublicMediaRepository media;

    public PublicImageResource(PublicProductImageRepository productImages, PublicMediaRepository media) {
        this.productImages = productImages;
        this.media = media;
    }

    @GetMapping("/product/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> productImage(@PathVariable("id") Long id) {
        return productImages.findPublishedImage(id).map(i -> image(i.getImage(), i.getImageContentType())).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/media/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> mediaImage(@PathVariable("id") Long id) {
        return media.findById(id).map(m -> image(m.getFile(), m.getFileContentType())).orElse(ResponseEntity.notFound().build());
    }

    private static ResponseEntity<byte[]> image(byte[] data, String type) {
        if (data == null || data.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String t = type == null ? "" : type.toLowerCase();
        boolean inline = INLINE.contains(t);
        return ResponseEntity.ok()
            .cacheControl(CACHE)
            .contentType(inline ? MediaType.parseMediaType(t) : MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, inline ? "inline" : "attachment")
            .header("X-Content-Type-Options", "nosniff")
            .header("Content-Security-Policy", "default-src 'none'; sandbox")
            .body(data);
    }
}
