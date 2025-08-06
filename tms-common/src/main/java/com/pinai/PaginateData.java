package com.pinai;

import java.io.Serializable;
import java.util.List;

/**
 * 表格分页数据对象
 * 
 * @author zhxk
 */
public class PaginateData implements Serializable
{
    private static final long serialVersionUID = 1L;


    /** 列表数据 */
    private List<?> rows;
    /** 分页信息 */
    private Pagination pagination;
    /**
     * 表格数据对象
     */
    public PaginateData()
    {
    }

    /**
     * 分页
     * 
     * @param list 列表数据
     */
    public PaginateData(List<?> list,Pagination pagination)
    {
        this.rows = list;
        this.pagination=pagination;
    }
    public List<?> getRows()
    {
        return rows;
    }

    public void setRows(List<?> rows)
    {
        this.rows = rows;
    }

    public Pagination getPagination() {
        return pagination;
    }

    public void setPagination(Pagination pagination) {
        this.pagination = pagination;
    }
}