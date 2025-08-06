package com.pinai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TJob;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 任务信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-19
 */
@Mapper
public interface TJobMapper extends BaseMapper<TJob>
{
    /**
     * 查询任务信息列表
     * 
     * @param tJob 任务信息
     * @return 任务信息集合
     */
    List<TJob> selectTJobList(TJob tJob);
}
