package com.pinai.server.thread.runnable;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.constant.AreaCode;
import com.pinai.constant.HttpRequestUrl;
import com.pinai.constant.PagerIpAddress;
import com.pinai.enums.*;
import com.pinai.modbus.ModbusUtils;
import com.pinai.po.TAreaStorage;
import com.pinai.po.TJob;
import com.pinai.po.TPager;
import com.pinai.service.ITAreaQrCodeService;
import com.pinai.service.ITAreaStorageService;
import com.pinai.service.ITJobService;
import com.pinai.service.ITPagerService;
import com.pinai.util.HttpUtil;
import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.code.DataType;
import com.serotonin.modbus4j.exception.ErrorResponseException;
import com.serotonin.modbus4j.exception.ModbusInitException;
import com.serotonin.modbus4j.exception.ModbusTransportException;
import com.serotonin.modbus4j.sero.messaging.WaitingRoomException;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.UUID;

/**
 * 测试工位
 */
@Slf4j
@Component
public class TestProduceRunnable implements Runnable {

    @Resource
    private ITJobService tJobService;
    @Resource
    private ITPagerService tPagerService;
    @Resource
    private ITAreaQrCodeService tAreaQrCodeService;
    @Resource
    private ITAreaStorageService storageService;

    public String HOST = PagerIpAddress.TEST_HOST;

    public int PORT = PagerIpAddress.TEST_PORT;

    @Override
    public void run() {
        try {
            // 常亮：已创建任务
            // 快闪，0.5秒：任务执行中
            // 慢闪，2秒：创建任务失败
            // 常灭：无执行中或已创建的任务
            ModbusMaster modbusMaster = ModbusUtils.getMaster(HOST, PORT);
            while (!ObjectUtil.isEmpty(modbusMaster)) {
                // 获取呼叫器信息
                TPager tPager = tPagerService.getOneByIp(HOST);
                // 查询呼叫器目前的任务信息
                TJob tJob;
                // 先查询该呼叫器是否已经存在执行中或在队列中的任务，有则不创建反之则建
                if (StringUtil.isNullOrEmpty(tPager.getJobId())) {
                    // 说明该呼叫器当前没有任务
                    tJob = null;
                } else {
                    // 说明该呼叫器当前存在任务
                    tJob = tJobService.getOneByJobId(tPager.getJobId());
                }
                // 获取橙色按钮值（1：代表亮，0：代表灭）----呼叫
                Number orangeButton = ModbusUtils.readHoldingRegister(modbusMaster, 1, 1, DataType.TWO_BYTE_INT_UNSIGNED);
                // 获取橙色按钮灯的值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                Number orangeButtonLamp = ModbusUtils.readHoldingRegister(modbusMaster, 1, 5, DataType.TWO_BYTE_INT_UNSIGNED);
                // 获取橙色的值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                Number orangeLamp = ModbusUtils.readHoldingRegister(modbusMaster, 1, 6, DataType.TWO_BYTE_INT_UNSIGNED);
                if (orangeButton.equals(1) && orangeButtonLamp.equals(2)) {
                    // 当tJob为空时，或者当上个任务的状态为已取消/已完成/创建失败且灯的值为0或3的时候，可以重新创建任务
                    if (ObjectUtils.isEmpty(tJob) ||
                            ((ObjectUtils.isNotEmpty(tJob) &&
                                    !StringUtil.isNullOrEmpty(tJob.getJobStatus()) &&
                                    (tJob.getJobStatus().equals(JobStatusEnum.已取消.getValue()) || tJob.getJobStatus().equals(JobStatusEnum.已完成.getValue()) ||
                                            tJob.getJobStatus().equals(JobStatusEnum.创建失败.getValue()))) && (orangeLamp.equals(0) || orangeLamp.equals(3)))) {
                        // 1、初始化任务
                        tJob = tAreaQrCodeService.getAgvJobStartEndInformation(AreaCode.TEST, PagerHollerTypeEnum.呼叫.getValue());
                        if (ObjectUtils.isNotEmpty(tJob)) {
                            // 2、调用rcs接口创建任务HttpUtil
                            JSONObject jsonObject = new JSONObject();
                            // shelfId---货架编号
                            // transferType---搬运类型
                            // destination---目的地点
                            // orderId---订单号，这个字段没啥用
                            // priority--优先级 见字典JobWeightEnum
                            JSONObject jsonData = jsonObject.fluentPut("shelfId", tJob.getStorageId()).fluentPut("transferType", "01").
                                    fluentPut("destination", tJob.getEndQrCode()).fluentPut("orderId", UUID.randomUUID().toString()).fluentPut("priority", tJob.getJobWeight());
                            String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.agvTaskReceiveApi, jsonData);
                            JSONObject dataObject = JSON.parseObject(data);
                            boolean success = (Boolean) dataObject.get("success");
                            if (success) {
                                String dataMessage = String.valueOf(dataObject.get("data"));
                                JSONObject objectTask = JSON.parseObject(dataMessage);
                                String taskId = String.valueOf(objectTask.get("taskId"));
                                if (!StringUtil.isNullOrEmpty(taskId)) {
                                    // 3、保存任务信息
                                    tJob.setJobId(taskId);
                                    tJob.setPagerIp(HOST);
                                    if (tJobService.save(tJob)) {
                                        // 创建成功，灯变成常亮，否则慢闪间隔2秒
                                        // value值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                                        // 创建任务后灯常亮
                                        ModbusUtils.write(modbusMaster, 6, 1);
                                    }
                                }
                            }
                        } else {
                            tJob = new TJob();
                            tJob.setHollerType(PagerHollerTypeEnum.呼叫.getValue());
                            tJob.setTouchOffStation(AreaEnum.测试工位.getAreaName());
                            tJob.setJobId(UUID.randomUUID().toString());
                            tJob.setPagerIp(HOST);
                            tJob.setJobStatus(JobStatusEnum.创建失败.getValue());
                            if (tJobService.save(tJob)) {
                                // 创建任务失败,慢闪2秒
                                ModbusUtils.write(modbusMaster, 6, 3);
                                ModbusUtils.write(modbusMaster, 1, 0);
                                ModbusUtils.write(modbusMaster, 5, 5);
                            }
                        }
                        // 更新呼叫器任务id
                        tPager.setJobId(tJob.getJobId());
                        tPagerService.updateById(tPager);
                    } else {
                        if (PagerHollerTypeEnum.呼叫.getValue().equals(tJob.getHollerType())) {
                            if (tJob.getJobStatus().equals(JobStatusEnum.执行中.getValue())) {
                                // 2快闪,间隔0.5秒---------任务执行中
                                ModbusUtils.write(modbusMaster, 6, 2);
                            } else if (tJob.getJobStatus().equals(JobStatusEnum.队列中.getValue())) {
                                // 任务队列中灯常亮
                                ModbusUtils.write(modbusMaster, 6, 1);
                            } else {
                                // 任务完成后灯常灭，4代表任务执行完成了
                                ModbusUtils.write(modbusMaster, 1, 0);
                                ModbusUtils.write(modbusMaster, 5, 4);
                                ModbusUtils.write(modbusMaster, 6, 0);
                                // 更新货架状态信息，状态无货、 标识为空
                                storageService.updateStorage(tJob.getStorageId(), null,
                                        AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue(), Long.valueOf(tJob.getEndQrCode()), tJob.getEndArea());
                            }
                        }

                    }
                }

                // 获取绿色按钮值（1：代表亮，0：代表灭）--放行
                Number greenButton = ModbusUtils.readHoldingRegister(modbusMaster, 1, 3, DataType.TWO_BYTE_INT_UNSIGNED);
                // 获取绿色按钮灯的值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                Number greenButtonLamp = ModbusUtils.readHoldingRegister(modbusMaster, 1, 7, DataType.TWO_BYTE_INT_UNSIGNED);
                // 获取绿色的值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                Number greenLamp = ModbusUtils.readHoldingRegister(modbusMaster, 1, 8, DataType.TWO_BYTE_INT_UNSIGNED);
                if (greenButton.equals(1) && greenButtonLamp.equals(2)) {
                    System.out.println("绿色按钮亮了");
                    // 当tJob为空时，或者当上个任务的状态为已取消/已完成/创建失败且灯的值为0或3的时候，可以重新创建任务
                    if (ObjectUtils.isEmpty(tJob) ||
                            ((ObjectUtils.isNotEmpty(tJob) &&
                                    !StringUtil.isNullOrEmpty(tJob.getJobStatus()) &&
                                    (tJob.getJobStatus().equals(JobStatusEnum.已取消.getValue()) || tJob.getJobStatus().equals(JobStatusEnum.已完成.getValue()) ||
                                            tJob.getJobStatus().equals(JobStatusEnum.创建失败.getValue()))) && (greenLamp.equals(0) || greenLamp.equals(3)))) {
                        // 1、初始化任务
                        tJob = tAreaQrCodeService.getAgvJobStartEndInformation(AreaCode.TEST, PagerHollerTypeEnum.放行.getValue());
                        if (ObjectUtils.isNotEmpty(tJob)) {
                            // 2、调用rcs接口创建任务HttpUtil
                            JSONObject jsonObject = new JSONObject();
                            // shelfId---货架编号
                            // transferType---搬运类型
                            // destination---目的地点
                            JSONObject jsonData = jsonObject.fluentPut("shelfId", tJob.getStorageId()).fluentPut("transferType", "01").
                                    fluentPut("destination", tJob.getEndQrCode()).fluentPut("orderId", UUID.randomUUID().toString()).fluentPut("priority", tJob.getJobWeight());
                            String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.agvTaskReceiveApi, jsonData);
                            JSONObject dataObject = JSON.parseObject(data);
                            boolean success = (Boolean) dataObject.get("success");
                            if (success) {
                                String dataMessage = String.valueOf(dataObject.get("data"));
                                JSONObject objectTask = JSON.parseObject(dataMessage);
                                String taskId = String.valueOf(objectTask.get("taskId"));
                                if (!StringUtil.isNullOrEmpty(taskId)) {
                                    // 3、保存任务信息
                                    tJob.setJobId(taskId);
                                    tJob.setPagerIp(HOST);
                                    if (tJobService.save(tJob)) {
                                        // 创建成功，灯变成常亮，否则慢闪间隔2秒
                                        // value值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                                        // 创建任务后灯常亮
                                        ModbusUtils.write(modbusMaster, 8, 1);
                                    }
                                }
                            }

                        } else {
                            tJob = new TJob();
                            tJob.setHollerType(PagerHollerTypeEnum.放行.getValue());
                            tJob.setTouchOffStation(AreaEnum.测试工位.getAreaName());
                            tJob.setJobId(UUID.randomUUID().toString());
                            tJob.setPagerIp(HOST);
                            tJob.setJobStatus(JobStatusEnum.创建失败.getValue());
                            if (tJobService.save(tJob)) {
                                // 创建任务失败,慢闪2秒
                                ModbusUtils.write(modbusMaster, 8, 3);
                            }
                        }
                        // 更新呼叫器任务id
                        tPager.setJobId(tJob.getJobId());
                        tPagerService.updateById(tPager);
                    } else {
                        if (PagerHollerTypeEnum.放行.getValue().equals(tJob.getHollerType())) {
                            if (tJob.getJobStatus().equals(JobStatusEnum.执行中.getValue())) {
                                // 2快闪,间隔0.5秒---------任务执行中
                                ModbusUtils.write(modbusMaster, 8, 2);
                            } else if (tJob.getJobStatus().equals(JobStatusEnum.队列中.getValue())) {
                                // 任务队列中灯常亮
                                ModbusUtils.write(modbusMaster, 8, 1);
                            } else {
                                // 任务完成后灯常灭，4代表任务执行完成了
                                ModbusUtils.write(modbusMaster, 3, 0);
                                ModbusUtils.write(modbusMaster, 7, 4);
                                ModbusUtils.write(modbusMaster, 8, 0);
                                // 查询该货架的状态
                                TAreaStorage tAreaStorage = storageService.geOneByStorageId(tJob.getStorageId());
                                if (AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue().equals(tAreaStorage.getStorageStatus())) {
                                    // 无产品
                                    // 更新货架状态信息，标记无产品
                                    storageService.updateStorage(tJob.getStorageId(), null,
                                            AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue(), Long.valueOf(tJob.getEndQrCode()), tJob.getEndArea());
                                } else {
                                    // 有产品
                                    // 更新货架状态信息，标记有产品、测试完成
                                    storageService.updateStorage(tJob.getStorageId(), MarkEnum.TEST_COMPLETE.getValue(),
                                            AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue(), Long.valueOf(tJob.getEndQrCode()), tJob.getEndArea());
                                }
                            }
                        }
                    }
                } else if (greenButtonLamp.equals(0)) {
                    System.out.println("绿色按钮灭");
                    // 长按取消任务----异常处理
                    if (ObjectUtils.isNotEmpty(tJob) && PagerHollerTypeEnum.放行.getValue().equals(tJob.getHollerType())) {
                        if (tJob.getJobStatus().equals(JobStatusEnum.队列中.getValue())) {
                            // 直接取消任务
                            // 更新rcs的任务状态
                            JSONObject jsonObject = new JSONObject();
                            // taskId---任务id
                            JSONObject jsonData = jsonObject.fluentPut("taskId", tJob.getJobId());
                            String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.cancelTaskApi, jsonData);
                            JSONObject dataObject = JSON.parseObject(data);
                            boolean success = (Boolean) dataObject.get("success");
                            if (success) {
                                // 更新tms的任务状态
                                if (tJobService.updateJobStatus(JobStatusEnum.已取消.getValue(), tJob)) {
                                    // 取消任务后灯常灭
                                    ModbusUtils.write(modbusMaster, 7, 4);
                                    ModbusUtils.write(modbusMaster, 8, 0);
                                }
                            }
                        } else if (tJob.getJobStatus().equals(JobStatusEnum.执行中.getValue())) {
                            // 呼叫按钮：取消执行中的任务
                            // 取消当前任务
                            // 更新rcs的任务状态
                            JSONObject jsonObject = new JSONObject();
                            // taskId---任务id
                            JSONObject jsonData = jsonObject.fluentPut("taskId", tJob.getJobId());
                            String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.cancelTaskApi, jsonData);
                            JSONObject dataObject = JSON.parseObject(data);
                            boolean success = (Boolean) dataObject.get("success");
                            if (success) {
                                // 更新tms的任务状态
                                if (tJobService.updateJobStatus(JobStatusEnum.已取消.getValue(), tJob)) {
                                    // 取消任务后灯常灭
                                    ModbusUtils.write(modbusMaster, 7, 4);
                                    ModbusUtils.write(modbusMaster, 8, 0);
                                }
                                // 新建任务从当前点返回至上个任务的发起点（优先级最高）
                                String startPoint = "";
                                TJob tNewJob = new TJob()
                                        .setJobStatus(JobStatusEnum.队列中.getValue())
                                        .setJobWeight(JobWeightEnum.最高.getLevel())
                                        .setPagerIp(HOST).setCreateTime(new Date())
                                        .setHollerType(PagerHollerTypeEnum.放行.getValue())
                                        .setStartQrCode(startPoint)
                                        .setEndQrCode(tJob.getStartQrCode())
                                        .setEndArea(tJob.getStartArea())
                                        .setTouchOffStation(AreaEnum.测试工位.getAreaName())
                                        .setStorageId(tJob.getStorageId());
                                //  调用rcs接口创建任务HttpUtil
                                JSONObject jsonObjectNew = new JSONObject();
                                // shelfId---货架编号
                                // transferType---搬运类型
                                // destination---目的地点
                                JSONObject jsonDataNew = jsonObjectNew.fluentPut("shelfId", tJob.getStorageId()).fluentPut("transferType", "01").
                                        fluentPut("destination", tJob.getEndQrCode()).fluentPut("orderId", UUID.randomUUID().toString()).fluentPut("priority", tJob.getJobWeight());
                                ;
                                String dataNew = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.agvTaskReceiveApi, jsonDataNew);
                                JSONObject dataObjectNew = JSON.parseObject(dataNew);
                                boolean successNew = (Boolean) dataObjectNew.get("success");
                                if (successNew) {
                                    String dataMessage = String.valueOf(dataObject.get("data"));
                                    JSONObject objectTask = JSON.parseObject(dataMessage);
                                    String taskId = String.valueOf(objectTask.get("taskId"));
                                    if (!StringUtil.isNullOrEmpty(taskId)) {
                                        // 3、保存任务信息
                                        tNewJob.setJobId(taskId);
                                        tNewJob.setPagerIp(HOST);
                                        if (tJobService.save(tNewJob)) {
                                            // 创建成功，灯变成常亮，否则慢闪间隔2秒
                                            // value值（0常灭  1常亮  2快闪,间隔0.5秒  3慢闪,间隔2秒）
                                            // 创建任务后灯常亮
                                            ModbusUtils.write(modbusMaster, 8, 1);
                                            // 更新标识，状态修改为空货架
                                            storageService.updateStorage(tJob.getStorageId(), null,
                                                    AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue(), Long.valueOf(tJob.getStartQrCode()), tJob.getStartArea());
                                        }
                                    }
                                }
                            }

                        } else if (tJob.getJobStatus().equals(JobStatusEnum.已完成.getValue())) {
                            // 查询该货架有没有在其他工序生成下一步操作
                            LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
                            queryWrapper.eq(TJob::getStorageId, tJob.getStorageId());
                            queryWrapper.gt(TJob::getCreateTime, tJob.getCreateTime());
                            queryWrapper.ne(TJob::getPagerIp, tJob.getPagerIp());
                            TJob tJob1 = tJobService.getOne(queryWrapper);
                            if (ObjectUtils.isEmpty(tJob1)) {
                                // 未对该货架执行且未生成下一步操作
                                // 搬运该货架至放置区，优先级最高;更新标识，状态修改为空货架
                                String taskId = tAreaQrCodeService.moveStorageAndUpdateStorage(HOST, tJob, null, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue(), AreaEnum.测试工位.getAreaName());
                                if (!StringUtil.isNullOrEmpty(taskId)) {
                                    // 更新呼叫器任务id
                                    tPager.setJobId(taskId);
                                    tPagerService.updateById(tPager);
                                }
                            } else if (ObjectUtils.isNotEmpty(tJob1) && JobStatusEnum.队列中.getValue().equals(tJob1.getJobStatus())) {
                                // 未对该货架执行且已生成下一步操作未执行
                                // 先取消未执行任务
                                // 提交到rcs
                                JSONObject jsonObject = new JSONObject();
                                // taskId---任务id
                                JSONObject jsonData = jsonObject.fluentPut("taskId", tJob.getJobId());
                                String data = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.cancelTaskApi, jsonData);
                                JSONObject dataObject = JSON.parseObject(data);
                                boolean success = (Boolean) dataObject.get("success");
                                if (success) {
                                    // 更新任务状态为已取消
                                    tJobService.updateJobStatus(JobStatusEnum.已取消.getValue(), tJob1);
                                    // 搬运该货架至放置区，优先级最高;更新标识，状态修改为空货架
                                    String taskId = tAreaQrCodeService.moveStorageAndUpdateStorage(HOST, tJob, null, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue(), AreaEnum.测试工位.getAreaName());
                                    if (!StringUtil.isNullOrEmpty(taskId)) {
                                        // 更新呼叫器任务id
                                        tPager.setJobId(taskId);
                                        tPagerService.updateById(tPager);
                                    }
                                }
                            } else {
                                // 该货架已执行或执行完成下一步操作，取消失败，不做任何操作
                            }
                        }
                    }
                }
            }
        } catch (ModbusInitException e) {
            throw new RuntimeException(e);
        } catch (ModbusTransportException e) {
            throw new RuntimeException(e);
        } catch (ErrorResponseException e) {
            throw new RuntimeException(e);
        }
    }

}