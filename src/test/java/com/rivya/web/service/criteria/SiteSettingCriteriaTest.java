package com.rivya.web.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class SiteSettingCriteriaTest {

    @Test
    void newSiteSettingCriteriaHasAllFiltersNullTest() {
        var siteSettingCriteria = new SiteSettingCriteria();
        assertThat(siteSettingCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void siteSettingCriteriaFluentMethodsCreatesFiltersTest() {
        var siteSettingCriteria = new SiteSettingCriteria();

        setAllFilters(siteSettingCriteria);

        assertThat(siteSettingCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void siteSettingCriteriaCopyCreatesNullFilterTest() {
        var siteSettingCriteria = new SiteSettingCriteria();
        var copy = siteSettingCriteria.copy();

        assertThat(siteSettingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(siteSettingCriteria)
        );
    }

    @Test
    void siteSettingCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var siteSettingCriteria = new SiteSettingCriteria();
        setAllFilters(siteSettingCriteria);

        var copy = siteSettingCriteria.copy();

        assertThat(siteSettingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(siteSettingCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var siteSettingCriteria = new SiteSettingCriteria();

        assertThat(siteSettingCriteria).hasToString("SiteSettingCriteria{}");
    }

    private static void setAllFilters(SiteSettingCriteria siteSettingCriteria) {
        siteSettingCriteria.id();
        siteSettingCriteria.settingKey();
        siteSettingCriteria.groupName();
        siteSettingCriteria.label();
        siteSettingCriteria.sortOrder();
        siteSettingCriteria.updatedAt();
        siteSettingCriteria.distinct();
    }

    private static Condition<SiteSettingCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getSettingKey()) &&
                condition.apply(criteria.getGroupName()) &&
                condition.apply(criteria.getLabel()) &&
                condition.apply(criteria.getSortOrder()) &&
                condition.apply(criteria.getUpdatedAt()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<SiteSettingCriteria> copyFiltersAre(SiteSettingCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getSettingKey(), copy.getSettingKey()) &&
                condition.apply(criteria.getGroupName(), copy.getGroupName()) &&
                condition.apply(criteria.getLabel(), copy.getLabel()) &&
                condition.apply(criteria.getSortOrder(), copy.getSortOrder()) &&
                condition.apply(criteria.getUpdatedAt(), copy.getUpdatedAt()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
