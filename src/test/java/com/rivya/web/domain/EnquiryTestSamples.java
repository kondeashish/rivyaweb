package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EnquiryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Enquiry getEnquirySample1() {
        return new Enquiry()
            .id(1L)
            .name("name1")
            .company("company1")
            .email("email1")
            .mobile("mobile1")
            .serviceRequired("serviceRequired1")
            .sourcePage("sourcePage1")
            .ipHash("ipHash1");
    }

    public static Enquiry getEnquirySample2() {
        return new Enquiry()
            .id(2L)
            .name("name2")
            .company("company2")
            .email("email2")
            .mobile("mobile2")
            .serviceRequired("serviceRequired2")
            .sourcePage("sourcePage2")
            .ipHash("ipHash2");
    }

    public static Enquiry getEnquiryRandomSampleGenerator() {
        return new Enquiry()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .company(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .mobile(UUID.randomUUID().toString())
            .serviceRequired(UUID.randomUUID().toString())
            .sourcePage(UUID.randomUUID().toString())
            .ipHash(UUID.randomUUID().toString());
    }
}
