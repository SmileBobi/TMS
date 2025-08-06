package com.pinai.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TAiMonitor;


/**
 * AI监测Service接口
 * 
 * @author pinai
 * @date 2023-02-27
 */
public interface ITAiMonitorService extends IService<TAiMonitor>
{
    /**
     * 查询AI监测列表
     * 
     * @param tAiMonitor AI监测
     * @return AI监测集合
     */
    List<TAiMonitor> selectTAiMonitorList(TAiMonitor tAiMonitor);
}
