package com.pinai.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.pinai.constant.HttpRequestUrl;
import com.pinai.enums.JobStatusEnum;
import com.pinai.modbus.ModbusUtils;
import com.pinai.po.TJob;
import com.pinai.service.ITJobService;
import com.pinai.util.HttpUtil;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * [任务状态获取]
 * 实时更新agv的任务状态信息
 *
 * @author ljzhong
 * @date 2023/02/24/17:16
 */
@Component
@Slf4j
public class TaskStatusJobHandler {

    @Resource
    private ITJobService tJobService;

    @Scheduled(cron = "0/1 * * * * ? ")
    public void doHandler() {
        try {
            this.exec();
        } catch (Exception e) {
            log.error("获取任务状态异常", e);
        }
    }

    private void exec() {
        // 获取队列中、执行中的任务
        List<String> jobStatus = new ArrayList<>();
        jobStatus.add(JobStatusEnum.执行中.getValue());
        jobStatus.add(JobStatusEnum.队列中.getValue());
        List<TJob> list = tJobService.listByStatus(jobStatus);
        JSONObject jsonObject = new JSONObject();
        JSONObject pageObject = new JSONObject();
        pageObject.put("pageNo", 0);
        pageObject.put("pageSize", 1);
        for (TJob job : list) {
            JSONObject jsonData = jsonObject.fluentPut("page", pageObject).fluentPut("taskId", job.getJobId());
            String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.taskQueryApi, jsonData);
            JSONObject dataObject = JSON.parseObject(data);
            boolean success = (Boolean) dataObject.get("success");
            if (success) {
                String dataMessage = String.valueOf(dataObject.get("data"));
                JSONObject objectTask = JSON.parseObject(dataMessage);
                String dataAll = String.valueOf(objectTask.get("data"));
                JSONArray objectDataAll = JSON.parseArray(dataAll);
                if (objectDataAll.size() > 0) {
                    String message = String.valueOf(objectDataAll.get(0));
                    JSONObject objectMessage = JSON.parseObject(message);
                    String taskStatus = String.valueOf(objectMessage.get("taskStatus"));
                    if (!taskStatus.equals(job.getJobStatus())) {
                        job.setJobStatus(taskStatus);
                        tJobService.updateById(job);
                    }
                }
            }
        }

    }
}
