package com.pinai.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TAreaStorageVo {

    /** 区域编码 */
    @ApiModelProperty(name = "areaCode" , value = "区域编码")
    private String areaCode;

    /** 货架状态 */
    @ApiModelProperty(name = "storageStatus" , value = "货架状态 1:有货,2:无货")
    private String storageStatus;

    /** 货架编码 */
    @ApiModelProperty(name = "storageId" , value = "货架编码")
    private String storageId;

    /** 标识 */
    @ApiModelProperty(name = "mark" , value = "标识")
    private String mark;

    /** 二维码地址/点位id */
    @ApiModelProperty(name = "pointId" , value = "二维码地址/点位id")
    private Long pointId;

    /** 所在区域 */
    @ApiModelProperty(name = "areaName" , value = "所在区域")
    private String areaName;

}
