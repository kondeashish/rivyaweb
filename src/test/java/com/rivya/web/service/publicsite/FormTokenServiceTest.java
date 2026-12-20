package com.rivya.web.service.publicsite;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class FormTokenServiceTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef-test";

    @Test
    void acceptsTokenAfterMinimumAgeAndRejectsTampering() {
        Instant t0 = Instant.parse("2026-11-11T10:00:00Z");
        String token = new FormTokenService(SECRET, Clock.fixed(t0, ZoneOffset.UTC)).issue();
        FormTokenService later = new FormTokenService(SECRET, Clock.fixed(t0.plusSeconds(10), ZoneOffset.UTC));
        assertThat(later.isValid(token)).isTrue();
        assertThat(later.isValid(token.replace('a', 'b').replace('1', '2'))).isFalse();
        assertThat(later.isValid("garbage")).isFalse();
    }

    @Test
    void rejectsTooFastAndExpired() {
        Instant t0 = Instant.parse("2026-11-11T10:00:00Z");
        String token = new FormTokenService(SECRET, Clock.fixed(t0, ZoneOffset.UTC)).issue();
        assertThat(new FormTokenService(SECRET, Clock.fixed(t0.plusSeconds(1), ZoneOffset.UTC)).isValid(token)).isFalse();
        assertThat(new FormTokenService(SECRET, Clock.fixed(t0.plusSeconds(3 * 3600), ZoneOffset.UTC)).isValid(token)).isFalse();
    }

    @Test
    void hashesIpWithoutRevealingIt() {
        FormTokenService s = new FormTokenService(SECRET, Clock.systemUTC());
        assertThat(s.hashIp("203.0.113.9")).hasSize(64).doesNotContain("203").isEqualTo(s.hashIp("203.0.113.9"));
    }
}
