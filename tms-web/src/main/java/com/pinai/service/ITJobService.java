package com.pinai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TJob;

import java.util.List;


/**
 * 任务信息Service接口
 *
 * @author pinai
 * @date 2022-12-19
 */
public interface ITJobService extends IService<TJob> {
    /**
     * 查询任务信息列表
     *
     * @param tJob 任务信息
     * @return 任务信息集合
     */
    List<TJob> selectTJobList(TJob tJob);

    /**
     * 查询该呼叫器队列中/执行中的任务
     *
     * @param pagerIp 呼叫器ip地址
     * @return
     */
    List<TJob> countByConditions(String pagerIp);

    /**
     * 根据jobid获取任务信息
     * @param jobId
     * @return
     */
    TJob getOneByJobId(String jobId);

    /**
     * 更新任务状态
     * @param status
     * @param tJob
     * @return
     */
    boolean updateJobStatus(String status, TJob tJob);

    /**
     * 根据状态获取任务信息
     * @param jobStatus
     * @return
     */
    List<TJob> listByStatus(List<String> jobStatus);
}
