package pl.training.shop.commons.data;

import java.util.Objects;

public final class Page {

    private final int number;
    private final int size;

    public Page(int number, int size) {
        this.number = number;
        this.size = size;
    }

    public int getOffset() {
        return number * size;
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
        if (!(other instanceof Page that)) {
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
        return "Page(number=" + number + ", size=" + size + ")";
    }

}
