package com.rivya.web.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MediaAssetTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static MediaAsset getMediaAssetSample1() {
        return new MediaAsset().id(1L).title("title1").altText("altText1");
    }

    public static MediaAsset getMediaAssetSample2() {
        return new MediaAsset().id(2L).title("title2").altText("altText2");
    }

    public static MediaAsset getMediaAssetRandomSampleGenerator() {
        return new MediaAsset().id(longCount.incrementAndGet()).title(UUID.randomUUID().toString()).altText(UUID.randomUUID().toString());
    }
}
