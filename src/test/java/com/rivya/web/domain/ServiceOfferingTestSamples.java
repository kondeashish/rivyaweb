package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ServiceOfferingTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static ServiceOffering getServiceOfferingSample1() {
        return new ServiceOffering()
            .id(1L)
            .title("title1")
            .slug("slug1")
            .summary("summary1")
            .offeringsTitle("offeringsTitle1")
            .icon("icon1")
            .metaDescription("metaDescription1")
            .sortOrder(1);
    }

    public static ServiceOffering getServiceOfferingSample2() {
        return new ServiceOffering()
            .id(2L)
            .title("title2")
            .slug("slug2")
            .summary("summary2")
            .offeringsTitle("offeringsTitle2")
            .icon("icon2")
            .metaDescription("metaDescription2")
            .sortOrder(2);
    }

    public static ServiceOffering getServiceOfferingRandomSampleGenerator() {
        return new ServiceOffering()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .slug(UUID.randomUUID().toString())
            .summary(UUID.randomUUID().toString())
            .offeringsTitle(UUID.randomUUID().toString())
            .icon(UUID.randomUUID().toString())
            .metaDescription(UUID.randomUUID().toString())
            .sortOrder(intCount.incrementAndGet());
    }
}
