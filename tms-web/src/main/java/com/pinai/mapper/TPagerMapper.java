package com.pinai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TPager;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 呼叫器信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-20
 */
@Mapper
public interface TPagerMapper extends BaseMapper<TPager>
{
    /**
     * 查询呼叫器信息列表
     * 
     * @param tPager 呼叫器信息
     * @return 呼叫器信息集合
     */
    List<TPager> selectTPagerList(TPager tPager);
}
