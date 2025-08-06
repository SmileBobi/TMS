package com.pinai.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TPagerVo {

    /** 呼叫器编号 */
    @ApiModelProperty(name = "pagerId" , value = "呼叫器编号")
    private String pagerId;

    /** 呼叫器ip地址 */
    @ApiModelProperty(name = "pagerIp" , value = "呼叫器ip地址")
    private String pagerIp;

    /** 呼叫器端口号 */
    @ApiModelProperty(name = "pagerPort" , value = "呼叫器端口号")
    private String pagerPort;

    /** 区域编码 */
    @ApiModelProperty(name = "areaCode" , value = "区域编码")
    private String areaCode;

    /** 区域名称 */
    @ApiModelProperty(name = "areaName" , value = "区域名称(0--默认1--工位2--放置区3--未老化区4--已老化区5--充电区)")
    private String areaName;

    /** 当前任务的id */
    @ApiModelProperty(name = "produceType" , value = "当前任务的id")
    private String jobId;

    /** 二维码 */
    @ApiModelProperty(name = "qrCode" , value = "二维码")
    private String qrCode;

    /** 点位id */
    @ApiModelProperty(name = "pointId" , value = "点位id")
    private String pointId;
}
