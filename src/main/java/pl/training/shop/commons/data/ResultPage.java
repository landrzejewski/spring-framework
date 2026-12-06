package pl.training.shop.commons.data;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class ResultPage<T> {

    private final List<T> items;
    private final long totalPages;
    private final int pageNumber;

    public ResultPage(List<T> items, long totalPages, int pageNumber) {
        this.items = items;
        this.totalPages = totalPages;
        this.pageNumber = pageNumber;
    }

    public <D> ResultPage<D> map(Function<T, D> mapper) {
        return new ResultPage<>(items.stream().map(mapper).toList(), totalPages, pageNumber);
    }

    public List<T> getItems() {
        return items;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ResultPage<?> that)) {
            return false;
        }
        return Objects.equals(items, that.items)
                && totalPages == that.totalPages
                && pageNumber == that.pageNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(items, totalPages, pageNumber);
    }

    @Override
    public String toString() {
        return "ResultPage(items=" + items + ", totalPages=" + totalPages + ", pageNumber=" + pageNumber + ")";
    }

}
