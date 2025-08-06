package com.pinai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TAreaStorageEdit;

import java.util.List;


/**
 * 货架状态修改记录Service接口
 * 
 * @author pinai
 * @date 2023-02-15
 */
public interface ITAreaStorageEditService extends IService<TAreaStorageEdit>
{
    /**
     * 查询货架状态修改记录列表
     * 
     * @param tAreaStorageEdit 货架状态修改记录
     * @return 货架状态修改记录集合
     */
    List<TAreaStorageEdit> selectTAreaStorageEditList(TAreaStorageEdit tAreaStorageEdit);
}
