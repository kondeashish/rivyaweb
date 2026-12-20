package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SitePageTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SitePage getSitePageSample1() {
        return new SitePage().id(1L).title("title1").slug("slug1").metaDescription("metaDescription1").sortOrder(1);
    }

    public static SitePage getSitePageSample2() {
        return new SitePage().id(2L).title("title2").slug("slug2").metaDescription("metaDescription2").sortOrder(2);
    }

    public static SitePage getSitePageRandomSampleGenerator() {
        return new SitePage()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .slug(UUID.randomUUID().toString())
            .metaDescription(UUID.randomUUID().toString())
            .sortOrder(intCount.incrementAndGet());
    }
}
