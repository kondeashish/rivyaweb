package com.rivya.web.domain;

import static com.rivya.web.domain.ServiceOfferingTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.rivya.web.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ServiceOfferingTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ServiceOffering.class);
        ServiceOffering serviceOffering1 = getServiceOfferingSample1();
        ServiceOffering serviceOffering2 = new ServiceOffering();
        assertThat(serviceOffering1).isNotEqualTo(serviceOffering2);

        serviceOffering2.setId(serviceOffering1.getId());
        assertThat(serviceOffering1).isEqualTo(serviceOffering2);

        serviceOffering2 = getServiceOfferingSample2();
        assertThat(serviceOffering1).isNotEqualTo(serviceOffering2);
    }
}
