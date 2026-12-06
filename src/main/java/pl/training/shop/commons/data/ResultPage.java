package pl.training.shop.commons.data;

import java.util.List;
import java.util.Objects;

public final class ResultPage<T> {

    private final List<T> data;
    private final int pageNumber;
    private final long totalPages;

    public ResultPage(List<T> data, int pageNumber, long totalPages) {
        this.data = data;
        this.pageNumber = pageNumber;
        this.totalPages = totalPages;
    }

    public List<T> getData() {
        return data;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public long getTotalPages() {
        return totalPages;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ResultPage<?> that)) {
            return false;
        }
        return Objects.equals(data, that.data)
                && pageNumber == that.pageNumber
                && totalPages == that.totalPages;
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, pageNumber, totalPages);
    }

    @Override
    public String toString() {
        return "ResultPage(data=" + data + ", pageNumber=" + pageNumber + ", totalPages=" + totalPages + ")";
    }

}
