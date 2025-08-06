package com.pinai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.enums.JobStatusEnum;
import com.pinai.mapper.TJobMapper;
import com.pinai.po.TJob;
import com.pinai.service.ITJobService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务信息Service业务层处理
 *
 * @author pinai
 * @date 2022-12-19
 */
@Service
public class TJobServiceImpl extends ServiceImpl<TJobMapper, TJob> implements ITJobService {
    @Resource
    private TJobMapper tJobMapper;

    /**
     * 查询任务信息列表
     *
     * @param tJob 任务信息
     * @return 任务信息
     */
    @Override
    public List<TJob> selectTJobList(TJob tJob) {
        return tJobMapper.selectTJobList(tJob);
    }

    /**
     * 查询该呼叫器队列中/执行中的任务
     *
     * @param pagerIp 呼叫器ip地址
     * @return
     */
    @Override
    public List<TJob> countByConditions(String pagerIp) {
        LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TJob::getPagerIp, pagerIp);
        // 执行中和队列中的任务
        List<String> jobStatus = new ArrayList<>();
        jobStatus.add(JobStatusEnum.执行中.getValue());
        jobStatus.add(JobStatusEnum.队列中.getValue());
        queryWrapper.in(TJob::getJobStatus, jobStatus);
        return tJobMapper.selectList(queryWrapper);
    }

    @Override
    public TJob getOneByJobId(String jobId) {
        LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TJob::getJobId, jobId);
        return super.getOne(queryWrapper);
    }

    @Override
    public boolean updateJobStatus(String status, TJob tJob) {
        LambdaUpdateWrapper<TJob> updateWrapper =Wrappers.lambdaUpdate();
        updateWrapper.eq(TJob::getJobStatus, status);
        return super.update(tJob,updateWrapper);
    }

    @Override
    public List<TJob> listByStatus(List<String> jobStatus) {
        LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.in(TJob::getJobStatus,jobStatus);
        return super.list(queryWrapper);
    }
}
