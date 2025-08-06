package com.pinai.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TAreaStorage;
import org.apache.ibatis.annotations.Mapper;


/**
 * 区域货架状态信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-08
 */
@Mapper
public interface TAreaStorageMapper extends BaseMapper<TAreaStorage>
{
    /**
     * 查询区域货架状态信息列表
     * 
     * @param tAreaStorage 区域货架状态信息
     * @return 区域货架状态信息集合
     */
    List<TAreaStorage> selectTAreaStorageList(TAreaStorage tAreaStorage);
}
