package com.pinai.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TArea;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 区域信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-08
 */
@Mapper
public interface TAreaMapper extends BaseMapper<TArea>
{
    /**
     * 查询区域信息列表
     * 
     * @param tArea 区域信息
     * @return 区域信息集合
     */
    List<TArea> selectTAreaList(TArea tArea);
}
