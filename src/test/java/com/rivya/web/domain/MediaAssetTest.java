package com.rivya.web.domain;

import static com.rivya.web.domain.MediaAssetTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MediaAssetTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MediaAsset.class);
        MediaAsset mediaAsset1 = getMediaAssetSample1();
        MediaAsset mediaAsset2 = new MediaAsset();
        assertThat(mediaAsset1).isNotEqualTo(mediaAsset2);

        mediaAsset2.setId(mediaAsset1.getId());
        assertThat(mediaAsset1).isEqualTo(mediaAsset2);

        mediaAsset2 = getMediaAssetSample2();
        assertThat(mediaAsset1).isNotEqualTo(mediaAsset2);
    }
}
