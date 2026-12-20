package com.rivya.web.web.rest.publicsite;

import com.rivya.web.service.publicsite.EnquiryIntakeService;
import com.rivya.web.service.publicsite.EnquiryIntakeService.Accepted;
import com.rivya.web.service.publicsite.EnquiryIntakeService.Ignored;
import com.rivya.web.service.publicsite.EnquiryIntakeService.Rejected;
import com.rivya.web.service.publicsite.EnquiryIntakeService.Result;
import com.rivya.web.service.publicsite.PublicDtos.EnquiryRequest;
import com.rivya.web.service.publicsite.PublicDtos.EnquiryResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Receives enquiries from the public website (contact page and product pages).
 * Set server.forward-headers-strategy=framework when running behind a proxy so the real client IP is used.
 */
@RestController
@RequestMapping("/api/public")
public class PublicEnquiryResource {

    private final EnquiryIntakeService intake;

    public PublicEnquiryResource(EnquiryIntakeService intake) {
        this.intake = intake;
    }

    @PostMapping("/enquiries")
    public ResponseEntity<EnquiryResponse> submit(@RequestBody EnquiryRequest body, HttpServletRequest request) {
        Result r = intake.submit(body, request.getRemoteAddr());
        if (r instanceof Accepted || r instanceof Ignored) {
            return ResponseEntity.status(HttpStatus.CREATED).body(new EnquiryResponse(true, "Thank you. We have received your enquiry.", Map.of()));
        }
        Rejected rej = (Rejected) r;
        HttpStatus status = rej.rateLimited() ? HttpStatus.TOO_MANY_REQUESTS : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(status).body(new EnquiryResponse(false, rej.message(), rej.errors()));
    }
}
