package com.rivya.web.domain;

import static com.rivya.web.domain.EnquiryTestSamples.*;
import static com.rivya.web.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EnquiryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Enquiry.class);
        Enquiry enquiry1 = getEnquirySample1();
        Enquiry enquiry2 = new Enquiry();
        assertThat(enquiry1).isNotEqualTo(enquiry2);

        enquiry2.setId(enquiry1.getId());
        assertThat(enquiry1).isEqualTo(enquiry2);

        enquiry2 = getEnquirySample2();
        assertThat(enquiry1).isNotEqualTo(enquiry2);
    }

    @Test
    void productTest() {
        Enquiry enquiry = getEnquiryRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        enquiry.setProduct(productBack);
        assertThat(enquiry.getProduct()).isEqualTo(productBack);

        enquiry.product(null);
        assertThat(enquiry.getProduct()).isNull();
    }
}
