package com.pinai.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TJobVo {
    /** 触发工位 */
    @ApiModelProperty(name = "touchOffStation" , value = "触发工位")
    private String touchOffStation;

    /** 呼叫类型。0:放行，1:呼叫 */
    @ApiModelProperty(name = "hollerType" , value = "呼叫类型。0:放行，1:呼叫")
    private String hollerType;

    /** 任务开始区域名称 */
    @ApiModelProperty(name = "startArea" , value = "任务开始区域名称")
    private String startArea;

    /** 任务结束区域名称 */
    @ApiModelProperty(name = "endArea" , value = "任务结束区域名称")
    private String endArea;

    /** 任务开始搬运二维码 */
    @ApiModelProperty(name = "startQrCode" , value = "任务开始搬运二维码")
    private String startQrCode;

    /** 任务结束搬运二维码 */
    @ApiModelProperty(name = "endQrCode" , value = "任务结束搬运二维码")
    private String endQrCode;

    /** 任务权重 (0-3，权重0位最高级)*/
    @ApiModelProperty(name = "jobWeight" , value = "任务权重 (0-3，权重0位最高级)")
    private String jobWeight;

    /** 任务状态。10：执行中，00：队列中，60：已完成，80：已取消,20:创建失败 */
    @ApiModelProperty(name = "jobStatus" ,value = "任务状态。10：执行中，00：队列中，60：已完成，80：已取消,20:创建失败")
    private String jobStatus;

    /*** 任务id*/
    @ApiModelProperty(name = "jobId", value = "任务id")
    private String jobId;

    /** 货架编号 */
    @ApiModelProperty(name = "storageId" , value = "货架编号")
    private String storageId;

    /** 呼叫器ip地址 */
    @ApiModelProperty(name = "pagerIp" , value = "呼叫器ip地址")
    private String pagerIp;
}
