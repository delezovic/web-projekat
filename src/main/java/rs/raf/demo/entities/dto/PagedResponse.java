package rs.raf.demo.entities.dto;

import java.util.List;

public class PagedResponse<T> {
    private List<T> items;
    private int totalPages;

    public PagedResponse(List<T> items, int totalPages) {
        this.items = items;
        this.totalPages = totalPages;
    }

    public List<T> getItems() { return items; }
    public int getTotalPages() { return totalPages; }
}
