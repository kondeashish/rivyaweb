package com.rivya.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Website settings read from application.yml under the {@code rivya:} key.
 *
 * <pre>
 * rivya:
 *   base-url: https://www.yourdomain.com
 *   form-secret: ${RIVYA_FORM_SECRET:}      # long random string
 *   enquiry-notify-to: info@yourdomain.com  # used when the CMS setting enquiry_email is empty
 *   enquiries-per-hour: 5
 * </pre>
 */
@Component
@ConfigurationProperties(prefix = "rivya", ignoreUnknownFields = false)
public class RivyaProperties {

    /** Public address of the website without a trailing slash, used for canonical links and the sitemap. */
    private String baseUrl = "http://localhost:8080";

    /** Secret used to sign enquiry-form tokens and anonymise IP addresses. Set a long random value in production. */
    private String formSecret = "";

    /** Fallback recipient for enquiry notifications. */
    private String enquiryNotifyTo = "";

    /** Maximum enquiries accepted per visitor (anonymised IP) per hour. */
    private int enquiriesPerHour = 5;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
    }

    public String getFormSecret() {
        return formSecret;
    }

    public void setFormSecret(String formSecret) {
        this.formSecret = formSecret;
    }

    public String getEnquiryNotifyTo() {
        return enquiryNotifyTo;
    }

    public void setEnquiryNotifyTo(String enquiryNotifyTo) {
        this.enquiryNotifyTo = enquiryNotifyTo;
    }

    public int getEnquiriesPerHour() {
        return enquiriesPerHour;
    }

    public void setEnquiriesPerHour(int enquiriesPerHour) {
        this.enquiriesPerHour = enquiriesPerHour;
    }
}
