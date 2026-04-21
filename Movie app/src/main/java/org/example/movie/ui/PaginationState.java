package org.example.movie.ui;

public class PaginationState {
    private int page = 1;
    private int totalPages = 1;

    public int page() {
        return page;
    }

    public void update(int page, int totalPages) {
        this.page = Math.max(1, page);
        this.totalPages = Math.max(1, totalPages);
    }

    public boolean hasNext() {
        return page < totalPages;
    }

    public boolean hasPrevious() {
        return page > 1;
    }

    public int nextPage() {
        if (hasNext()) {
            page++;
        }
        return page;
    }

    public int previousPage() {
        if (hasPrevious()) {
            page--;
        }
        return page;
    }

    public void reset() {
        page = 1;
        totalPages = 1;
    }
}

