package pl.training.shop.commons.data;

import java.util.Objects;

public final class PageDefinition {

    private final int number;
    private final int size;

    public PageDefinition(int number, int size) {
        this.number = number;
        this.size = size;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PageDefinition that)) {
            return false;
        }
        return number == that.number
                && size == that.size;
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, size);
    }

    @Override
    public String toString() {
        return "PageDefinition(number=" + number + ", size=" + size + ")";
    }

}
