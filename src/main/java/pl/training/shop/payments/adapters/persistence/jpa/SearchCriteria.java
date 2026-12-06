package pl.training.shop.payments.adapters.persistence.jpa;

import java.util.Objects;

public final class SearchCriteria {

    private final String propertyName;
    private final Object value;
    private final Matcher matcher;

    public SearchCriteria(String propertyName, Object value, Matcher matcher) {
        this.propertyName = propertyName;
        this.value = value;
        this.matcher = matcher;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public Object getValue() {
        return value;
    }

    public Matcher getMatcher() {
        return matcher;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SearchCriteria that)) {
            return false;
        }
        return Objects.equals(propertyName, that.propertyName)
                && Objects.equals(value, that.value)
                && Objects.equals(matcher, that.matcher);
    }

    @Override
    public int hashCode() {
        return Objects.hash(propertyName, value, matcher);
    }

    @Override
    public String toString() {
        return "SearchCriteria(propertyName=" + propertyName
                + ", value=" + value
                + ", matcher=" + matcher
                + ")";
    }

    public enum Matcher {

        EQUAL, NOT_EQUAL, START_WITH

    }

}
