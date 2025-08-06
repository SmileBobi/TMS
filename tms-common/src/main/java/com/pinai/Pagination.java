package com.pinai;

/**
 * @author zhxk
 * @date 2020/9/14 10:46
 * @Description
 */
public class Pagination {
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private int current;
    /**每页条数 */
    private int pageSize;
    /**共多少页 */
    private int pages;

    public long getTotal()
    {
        return total;
    }

    public void setTotal(long total)
    {
        this.total = total;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }
}
