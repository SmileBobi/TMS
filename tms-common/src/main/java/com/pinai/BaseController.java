package com.pinai;



import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * web层通用数据处理
 * @author E490
 */
public class BaseController
{
    protected final Logger logger = LoggerFactory.getLogger(BaseController.class);

    /**
     * 响应请求分页数据
     */
    protected PaginateData getDataTable(List<?> list)
    {
            PaginateData rspData = new PaginateData();
            //分页
            PageInfo pageInfo=new PageInfo<>(list);
            Pagination pagination = new Pagination();
            pagination.setTotal(pageInfo.getTotal());
            pagination.setCurrent(pageInfo.getPageNum());
            pagination.setPageSize(pageInfo.getPageSize());
            pagination.setPages(pageInfo.getPages());
            rspData.setPagination(pagination);
            rspData.setRows(list);
        return rspData;
    }

    /**
     * 响应请求分页数据
     */
    protected PaginateData getDataTableVo(List<?> list,List<?> result)
    {
        PaginateData rspData = new PaginateData();
        //分页
        PageInfo pageInfo=new PageInfo<>(list);
        Pagination pagination = new Pagination();
        pagination.setTotal(pageInfo.getTotal());
        pagination.setCurrent(pageInfo.getPageNum());
        pagination.setPageSize(pageInfo.getPageSize());
        pagination.setPages(pageInfo.getPages());
        rspData.setPagination(pagination);
        rspData.setRows(result);
        return rspData;
    }

}
