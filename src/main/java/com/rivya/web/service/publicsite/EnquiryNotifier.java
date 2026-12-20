package com.rivya.web.service.publicsite;

import com.rivya.web.config.RivyaProperties;
import com.rivya.web.domain.Enquiry;
import com.rivya.web.repository.publicsite.PublicEnquiryRepository;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Emails the team when an enquiry arrives. Sending happens asynchronously after the enquiry
 * is committed, so a slow mail server never delays the visitor. The result is recorded in
 * Enquiry.emailSent, so the CMS shows enquiries whose notification failed.
 */
@Service
public class EnquiryNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(EnquiryNotifier.class);
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));

    private final JavaMailSender mailSender;
    private final PublicEnquiryRepository enquiryRepository;
    private final PublicContentService content;
    private final RivyaProperties props;
    private final TransactionTemplate tx;
    private final String from;
    private final EnquiryNotifier self;

    public EnquiryNotifier(
        JavaMailSender mailSender,
        PublicEnquiryRepository enquiryRepository,
        PublicContentService content,
        RivyaProperties props,
        TransactionTemplate tx,
        @Value("${jhipster.mail.from:no-reply@localhost}") String from,
        @Lazy EnquiryNotifier self
    ) {
        this.mailSender = mailSender;
        this.enquiryRepository = enquiryRepository;
        this.content = content;
        this.props = props;
        this.tx = tx;
        this.from = from;
        this.self = self;
    }

    /** Schedules the notification once the current transaction commits. */
    public void notifyAfterCommit(Long enquiryId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        self.sendAsync(enquiryId);
                    }
                }
            );
        } else {
            self.sendAsync(enquiryId);
        }
    }

    @Async
    public void sendAsync(Long enquiryId) {
        Enquiry e = tx.execute(status -> enquiryRepository.findById(enquiryId).map(this::touchProduct).orElse(null));
        if (e == null) {
            return;
        }
        String to = content.setting("enquiry_email");
        if (to.isBlank()) {
            to = props.getEnquiryNotifyTo();
        }
        boolean sent = false;
        if (to == null || to.isBlank()) {
            LOG.warn("Enquiry {} stored, but no recipient is configured (CMS setting enquiry_email or rivya.enquiry-notify-to).", enquiryId);
        } else {
            try {
                var msg = mailSender.createMimeMessage();
                var helper = new MimeMessageHelper(msg, false, StandardCharsets.UTF_8.name());
                helper.setTo(to.trim());
                helper.setFrom(from);
                helper.setReplyTo(e.getEmail());
                helper.setSubject("New website enquiry from " + e.getName());
                helper.setText(body(e), false);
                mailSender.send(msg);
                sent = true;
            } catch (Exception ex) {
                LOG.error("Could not send notification for enquiry {}: {}", enquiryId, ex.getMessage());
            }
        }
        final boolean result = sent;
        tx.executeWithoutResult(status -> enquiryRepository.findById(enquiryId).ifPresent(x -> x.setEmailSent(result)));
    }

    private Enquiry touchProduct(Enquiry e) {
        if (e.getProduct() != null) {
            e.getProduct().getName(); // initialise lazy relation inside the transaction
        }
        return e;
    }

    private String body(Enquiry e) {
        StringBuilder b = new StringBuilder("A new enquiry was received on the website.\n\n");
        b.append("Name: ").append(e.getName()).append('\n');
        b.append("Company: ").append(blank(e.getCompany())).append('\n');
        b.append("Email: ").append(e.getEmail()).append('\n');
        b.append("Mobile: ").append(e.getMobile()).append('\n');
        b.append("Service required: ").append(blank(e.getServiceRequired())).append('\n');
        if (e.getProduct() != null) {
            b.append("Product: ").append(e.getProduct().getName()).append('\n');
        }
        b.append("Page: ").append(blank(e.getSourcePage())).append('\n');
        b.append("Consent given: Yes, ").append(WHEN.format(e.getConsentAt())).append(" IST\n\n");
        b.append("Message:\n").append(e.getMessage()).append("\n\n");
        b.append("Open in CMS: ").append(props.getBaseUrl()).append("/enquiry/").append(e.getId()).append("/edit\n");
        return b.toString();
    }

    private static String blank(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
