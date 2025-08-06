package com.pinai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TAreaStorageEdit;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 货架状态修改记录Mapper接口
 * 
 * @author pinai
 * @date 2023-02-15
 */
@Mapper
public interface TAreaStorageEditMapper extends BaseMapper<TAreaStorageEdit>
{
    /**
     * 查询货架状态修改记录列表
     * 
     * @param tAreaStorageEdit 货架状态修改记录
     * @return 货架状态修改记录集合
     */
    List<TAreaStorageEdit> selectTAreaStorageEditList(TAreaStorageEdit tAreaStorageEdit);
}
