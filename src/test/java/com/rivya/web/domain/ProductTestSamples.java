package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ProductTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Product getProductSample1() {
        return new Product()
            .id(1L)
            .name("name1")
            .slug("slug1")
            .tagline("tagline1")
            .category("category1")
            .summary("summary1")
            .icon("icon1")
            .metaDescription("metaDescription1")
            .sortOrder(1);
    }

    public static Product getProductSample2() {
        return new Product()
            .id(2L)
            .name("name2")
            .slug("slug2")
            .tagline("tagline2")
            .category("category2")
            .summary("summary2")
            .icon("icon2")
            .metaDescription("metaDescription2")
            .sortOrder(2);
    }

    public static Product getProductRandomSampleGenerator() {
        return new Product()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .slug(UUID.randomUUID().toString())
            .tagline(UUID.randomUUID().toString())
            .category(UUID.randomUUID().toString())
            .summary(UUID.randomUUID().toString())
            .icon(UUID.randomUUID().toString())
            .metaDescription(UUID.randomUUID().toString())
            .sortOrder(intCount.incrementAndGet());
    }
}
