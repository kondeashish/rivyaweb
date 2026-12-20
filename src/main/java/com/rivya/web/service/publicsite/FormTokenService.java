package com.rivya.web.service.publicsite;

import com.rivya.web.config.RivyaProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Signed, time-stamped tokens for the public enquiry form (no cookies needed),
 * and one-way hashing of visitor IP addresses (raw IPs are never stored).
 */
@Service
public class FormTokenService {

    private static final Logger LOG = LoggerFactory.getLogger(FormTokenService.class);
    static final long MIN_AGE_SECONDS = 3;
    static final long MAX_AGE_SECONDS = 2 * 60 * 60;

    private final byte[] key;
    private final Clock clock;

    @Autowired
    public FormTokenService(RivyaProperties props) {
        this(props.getFormSecret(), Clock.systemUTC());
    }

    FormTokenService(String secret, Clock clock) {
        if (secret == null || secret.length() < 32) {
            LOG.warn("rivya.form-secret is missing or short; using a random key. Set RIVYA_FORM_SECRET in production.");
            byte[] k = new byte[32];
            new SecureRandom().nextBytes(k);
            this.key = k;
        } else {
            this.key = secret.getBytes(StandardCharsets.UTF_8);
        }
        this.clock = clock;
    }

    public String issue() {
        String ts = Long.toString(clock.instant().getEpochSecond());
        return ts + "." + hmac("form|" + ts);
    }

    /** True when the token was issued by us, at least 3 seconds ago (people, not bots) and within 2 hours. */
    public boolean isValid(String token) {
        if (token == null) {
            return false;
        }
        int dot = token.indexOf('.');
        if (dot <= 0) {
            return false;
        }
        String ts = token.substring(0, dot);
        if (!ts.chars().allMatch(Character::isDigit) || ts.length() > 12) {
            return false;
        }
        byte[] expected = hmac("form|" + ts).getBytes(StandardCharsets.UTF_8);
        byte[] given = token.substring(dot + 1).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, given)) {
            return false;
        }
        long age = clock.instant().getEpochSecond() - Long.parseLong(ts);
        return age >= MIN_AGE_SECONDS && age <= MAX_AGE_SECONDS;
    }

    public String hashIp(String ip) {
        return hmac("ip|" + (ip == null ? "" : ip));
    }

    private String hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC unavailable", e);
        }
    }
}
