package com.immersiveconvergence.core.manual.nav;

public final class RowPager {
    private final int total;
    private final int rowsPerPage;

    public RowPager(int total, int rowsPerPage) {
        this.total = Math.max(0, total);
        this.rowsPerPage = Math.max(1, rowsPerPage);
    }

    public int rowsPerPage() { return rowsPerPage; }

    public int pageCount() { return (total + rowsPerPage - 1) / rowsPerPage; }

    public int spreadCount() { return Math.max(1, (pageCount() + 1) / 2); }

    public int firstRow(int page) { return Math.min(total, Math.max(0, page) * rowsPerPage); }

    public int rowCount(int page) {
        if (page < 0) { return 0; }
        return Math.min(total, firstRow(page) + rowsPerPage) - firstRow(page);
    }
}
