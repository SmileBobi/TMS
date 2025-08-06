package com.pinai.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TAiMonitor;
import org.apache.ibatis.annotations.Mapper;


/**
 * AI监测Mapper接口
 * 
 * @author pinai
 * @date 2023-02-27
 */
@Mapper
public interface TAiMonitorMapper extends BaseMapper<TAiMonitor>
{
    /**
     * 查询AI监测列表
     * 
     * @param tAiMonitor AI监测
     * @return AI监测集合
     */
    List<TAiMonitor> selectTAiMonitorList(TAiMonitor tAiMonitor);
}
