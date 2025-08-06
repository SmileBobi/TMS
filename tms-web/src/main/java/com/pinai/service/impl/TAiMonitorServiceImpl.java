package com.pinai.service.impl;

import com.pinai.mapper.TAiMonitorMapper;
import com.pinai.po.TAiMonitor;
import com.pinai.service.ITAiMonitorService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;

/**
 * AI监测Service业务层处理
 *
 * @author pinai
 * @date 2023-02-27
 */
@Service
public class TAiMonitorServiceImpl extends ServiceImpl<TAiMonitorMapper, TAiMonitor> implements ITAiMonitorService {
    @Resource
    private TAiMonitorMapper tAiMonitorMapper;

    /**
     * 查询AI监测列表
     *
     * @param tAiMonitor AI监测
     * @return AI监测
     */
    @Override
    public List<TAiMonitor> selectTAiMonitorList(TAiMonitor tAiMonitor) {
        return tAiMonitorMapper.selectTAiMonitorList(tAiMonitor);
    }
}
