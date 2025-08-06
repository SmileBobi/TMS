package com.pinai.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class Result {

    /** 点位 */
    @ApiModelProperty(name = "pointId" , value = "点位")
    private Long pointId;

    /** 状态 */
    @ApiModelProperty(name = "status" , value = "状态 1-无货架 2-空货架 3-货架非空")
    private Long status;

    /** 摄像头编码 */
    @ApiModelProperty(name = "cameraId" , value = "摄像头编码")
    private String cameraId;
}
