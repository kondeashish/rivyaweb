package com.rivya.web.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class EnquiryCriteriaTest {

    @Test
    void newEnquiryCriteriaHasAllFiltersNullTest() {
        var enquiryCriteria = new EnquiryCriteria();
        assertThat(enquiryCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void enquiryCriteriaFluentMethodsCreatesFiltersTest() {
        var enquiryCriteria = new EnquiryCriteria();

        setAllFilters(enquiryCriteria);

        assertThat(enquiryCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void enquiryCriteriaCopyCreatesNullFilterTest() {
        var enquiryCriteria = new EnquiryCriteria();
        var copy = enquiryCriteria.copy();

        assertThat(enquiryCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(enquiryCriteria)
        );
    }

    @Test
    void enquiryCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var enquiryCriteria = new EnquiryCriteria();
        setAllFilters(enquiryCriteria);

        var copy = enquiryCriteria.copy();

        assertThat(enquiryCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(enquiryCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var enquiryCriteria = new EnquiryCriteria();

        assertThat(enquiryCriteria).hasToString("EnquiryCriteria{}");
    }

    private static void setAllFilters(EnquiryCriteria enquiryCriteria) {
        enquiryCriteria.id();
        enquiryCriteria.name();
        enquiryCriteria.company();
        enquiryCriteria.email();
        enquiryCriteria.mobile();
        enquiryCriteria.serviceRequired();
        enquiryCriteria.sourcePage();
        enquiryCriteria.consentAt();
        enquiryCriteria.ipHash();
        enquiryCriteria.status();
        enquiryCriteria.emailSent();
        enquiryCriteria.createdAt();
        enquiryCriteria.productId();
        enquiryCriteria.distinct();
    }

    private static Condition<EnquiryCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getCompany()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getMobile()) &&
                condition.apply(criteria.getServiceRequired()) &&
                condition.apply(criteria.getSourcePage()) &&
                condition.apply(criteria.getConsentAt()) &&
                condition.apply(criteria.getIpHash()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getEmailSent()) &&
                condition.apply(criteria.getCreatedAt()) &&
                condition.apply(criteria.getProductId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<EnquiryCriteria> copyFiltersAre(EnquiryCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getCompany(), copy.getCompany()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getMobile(), copy.getMobile()) &&
                condition.apply(criteria.getServiceRequired(), copy.getServiceRequired()) &&
                condition.apply(criteria.getSourcePage(), copy.getSourcePage()) &&
                condition.apply(criteria.getConsentAt(), copy.getConsentAt()) &&
                condition.apply(criteria.getIpHash(), copy.getIpHash()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getEmailSent(), copy.getEmailSent()) &&
                condition.apply(criteria.getCreatedAt(), copy.getCreatedAt()) &&
                condition.apply(criteria.getProductId(), copy.getProductId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
