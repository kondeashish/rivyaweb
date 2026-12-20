package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SiteSettingTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SiteSetting getSiteSettingSample1() {
        return new SiteSetting().id(1L).settingKey("settingKey1").groupName("groupName1").label("label1").sortOrder(1);
    }

    public static SiteSetting getSiteSettingSample2() {
        return new SiteSetting().id(2L).settingKey("settingKey2").groupName("groupName2").label("label2").sortOrder(2);
    }

    public static SiteSetting getSiteSettingRandomSampleGenerator() {
        return new SiteSetting()
            .id(longCount.incrementAndGet())
            .settingKey(UUID.randomUUID().toString())
            .groupName(UUID.randomUUID().toString())
            .label(UUID.randomUUID().toString())
            .sortOrder(intCount.incrementAndGet());
    }
}
