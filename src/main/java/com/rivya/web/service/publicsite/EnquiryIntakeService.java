package com.rivya.web.service.publicsite;

import com.rivya.web.config.RivyaProperties;
import com.rivya.web.domain.Enquiry;
import com.rivya.web.domain.Product;
import com.rivya.web.domain.enumeration.EnquiryStatus;
import com.rivya.web.repository.publicsite.PublicEnquiryRepository;
import com.rivya.web.repository.publicsite.PublicProductRepository;
import com.rivya.web.service.publicsite.PublicDtos.EnquiryRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Validates and stores enquiries from the public website, then triggers an email notification. */
@Service
public class EnquiryIntakeService {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private static final Pattern MOBILE = Pattern.compile("^\\+?[0-9][0-9\\s\\-()]{6,18}$");
    private static final Pattern SOURCE = Pattern.compile("^/(contact|products/[a-z0-9-]{1,120})$");

    private final PublicEnquiryRepository enquiryRepository;
    private final PublicProductRepository productRepository;
    private final FormTokenService tokens;
    private final EnquiryNotifier notifier;
    private final RivyaProperties props;

    public EnquiryIntakeService(
        PublicEnquiryRepository enquiryRepository,
        PublicProductRepository productRepository,
        FormTokenService tokens,
        EnquiryNotifier notifier,
        RivyaProperties props
    ) {
        this.enquiryRepository = enquiryRepository;
        this.productRepository = productRepository;
        this.tokens = tokens;
        this.notifier = notifier;
        this.props = props;
    }

    public sealed interface Result permits Accepted, Rejected, Ignored {}

    public record Accepted(Long id) implements Result {}

    public record Rejected(String message, Map<String, String> errors, boolean rateLimited) implements Result {}

    /** Bot detected through the hidden field: report success without storing anything. */
    public record Ignored() implements Result {}

    @Transactional
    public Result submit(EnquiryRequest req, String clientIp) {
        if (req == null) {
            return new Rejected("Please complete the form.", Map.of(), false);
        }
        if (req.website() != null && !req.website().isBlank()) {
            return new Ignored();
        }
        String name = oneLine(req.name(), 120);
        String company = oneLine(req.company(), 160);
        String email = oneLine(req.email(), 190);
        String mobile = oneLine(req.mobile(), 25);
        String service = oneLine(req.serviceRequired(), 160);
        String message = text(req.message(), 3000);
        String source = req.sourcePage() != null && SOURCE.matcher(req.sourcePage()).matches() ? req.sourcePage() : "/contact";

        Map<String, String> errors = new LinkedHashMap<>();
        if (name.isEmpty()) errors.put("name", "Enter your name.");
        if (!EMAIL.matcher(email).matches()) errors.put("email", "Enter a valid email address, like name@example.com.");
        if (mobile.isEmpty()) errors.put("mobile", "Enter your mobile number.");
        else if (!MOBILE.matcher(mobile).matches()) errors.put("mobile", "Enter a valid mobile number, using digits and an optional + country code.");
        if (message.isEmpty()) errors.put("message", "Tell us briefly about your requirement.");
        if (!Boolean.TRUE.equals(req.consent())) errors.put("consent", "Please tick this box to agree before sending.");
        if (!errors.isEmpty()) {
            return new Rejected("Please correct the highlighted fields.", errors, false);
        }
        if (!tokens.isValid(req.token())) {
            return new Rejected("The form expired or was sent too quickly. Please try again.", Map.of(), false);
        }

        String ipHash = tokens.hashIp(clientIp);
        long recent = enquiryRepository.countRecent(ipHash, Instant.now().minus(Duration.ofHours(1)));
        if (recent >= props.getEnquiriesPerHour()) {
            return new Rejected("We have received several messages from you recently. Please try again later or email us directly.", Map.of(), true);
        }

        Product product = null;
        if (req.productId() != null) {
            product = productRepository.findById(req.productId()).filter(p -> Boolean.TRUE.equals(p.getPublished())).orElse(null);
        }

        Instant now = Instant.now();
        Enquiry e = new Enquiry();
        e.setName(name);
        e.setCompany(company);
        e.setEmail(email);
        e.setMobile(mobile);
        e.setServiceRequired(service);
        e.setMessage(message);
        e.setSourcePage(source);
        e.setConsentAt(now);
        e.setIpHash(ipHash);
        e.setStatus(EnquiryStatus.NEW);
        e.setEmailSent(false);
        e.setCreatedAt(now);
        e.setProduct(product);
        Enquiry saved = enquiryRepository.save(e);

        notifier.notifyAfterCommit(saved.getId());
        return new Accepted(saved.getId());
    }

    static String oneLine(String v, int max) {
        if (v == null) return "";
        String s = v.replace("\u0000", "").replaceAll("[\\r\\n\\t]+", " ").trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    static String text(String v, int max) {
        if (v == null) return "";
        String s = v.replace("\u0000", "").replace("\r\n", "\n").replace('\r', '\n').trim();
        return s.length() > max ? s.substring(0, max) : s;
    }
}
