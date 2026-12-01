package paging;

import java.util.List;

public record Page<T>(List<T> items, int totalSize,int pageSize) {
    /***
     * returns the number of pages
     * @return total number of pages
     */
    public int totalPages() {
        return Math.max(1, (totalSize + pageSize - 1) / pageSize);
    }
}
