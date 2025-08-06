package com.pinai.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TAreaQrCodeVo {
    /** 区域编码 */
    @ApiModelProperty(name = "areaCode" , value = "区域编码")
    private String areaCode;

    /** 区域名称(0--默认1--工位2--放置区3--未老化区4--已老化区5--充电区) */
    @ApiModelProperty(name = "areaName" , value = "区域名称(0--默认1--工位2--放置区3--未老化区4--已老化区5--充电区)")
    private String areaName;

    /** 工序类型(0--测试1--吹热缩管2--老化3--包装4--充电) */
    @ApiModelProperty(name = "produceType" , value = "工序类型(0--测试1--吹热缩管2--老化3--包装4--充电)")
    private String produceType;

    /** 二维码 */
    @ApiModelProperty(name = "qrCode" , value = "二维码")
    private String qrCode;

    /** 点位id */
    @ApiModelProperty(name = "pointId" , value = "点位id")
    private String pointId;

}

