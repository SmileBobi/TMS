package com.pinai.po;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pinai.model.Update;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

import static com.baomidou.mybatisplus.annotation.FieldFill.INSERT;
import static com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE;

/**
 * 任务信息对象 t_job
 *
 * @author pinai
 * @date 2022-12-19
 * @NotNull 主要用在基本数据类型上(Int ， Integer ， Double)
 * @NotBlank 检查约束 (字符串) 是不是Null还有被Trim的长度是否大于0,只对字符串,且会去掉前后空格.
 * @NotEmpty 检查(集合)约束元素是否为NULL或者是EMPTY
 * JsonIgnore
 */
@Data
@Accessors(chain = true)
@TableName("t_job")
public class TJob implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(groups = {Update.class}, message = "ID不能为空")
    @ApiModelProperty(name = "id", value = "$column.columnComment")
    private Long id;

    /**
     * 触发工位
     */
    @ApiModelProperty(name = "touchOffStation", value = "触发工位")
    private String touchOffStation;

    /**
     * 呼叫类型。0:放行，1:呼叫
     */
    @ApiModelProperty(name = "hollerType", value = "呼叫类型。0:放行，1:呼叫")
    private String hollerType;

    /**
     * 任务开始区域名称
     */
    @ApiModelProperty(name = "startArea", value = "任务开始区域名称")
    private String startArea;

    /**
     * 任务结束区域名称
     */
    @ApiModelProperty(name = "endArea", value = "任务结束区域名称")
    private String endArea;

    /**
     * 任务开始搬运二维码
     */
    @ApiModelProperty(name = "startQrCode", value = "任务开始搬运二维码")
    private String startQrCode;

    /**
     * 任务结束搬运二维码
     */
    @ApiModelProperty(name = "endQrCode", value = "任务结束搬运二维码")
    private String endQrCode;

    /**
     * 任务权重 (0-3，权重0位最高级)
     */
    @ApiModelProperty(name = "jobWeight", value = "任务权重(0-3，权重0位最高级)")
    private String jobWeight;

    /*** 任务状态。10：执行中，00：队列中，60：已完成，80：已取消,20:创建失败 */
    @ApiModelProperty(name = "jobStatus", value = "任务状态。10：执行中，00：队列中，60：已完成，80：已取消,20:创建失败")
    private String jobStatus;

    /*** 任务id */
    @ApiModelProperty(name = "jobId", value = "任务id")
    private String jobId;

    /**
     * 货架编号
     */
    @ApiModelProperty(name = "storageId", value = "货架编号")
    private String storageId;

    /**
     * 呼叫器ip地址
     */
    @ApiModelProperty(name = "pagerIp", value = "呼叫器ip地址")
    private String pagerIp;

    /**
     * 创建用户
     */
    @ApiModelProperty(name = "createUser", value = "创建用户")
    private String createUser;

    /**
     * 更新用户
     */
    @ApiModelProperty(name = "updateUser", value = "更新用户")
    private String updateUser;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = INSERT)
    @ApiModelProperty(name = "createTime", value = "创建时间", hidden = true)
    private Date createTime;

    /**
     * 修改时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = INSERT_UPDATE)
    @ApiModelProperty(name = "updateTime", value = "修改时间", hidden = true)
    private Date updateTime;

    /**
     * 删除状态（0--未删除1--已删除）
     */
    @TableLogic
    @TableField(fill = INSERT)
    @JsonIgnore
    @ApiModelProperty(name = "delFlag", value = "删除状态（0--未删除1--已删除）", hidden = true)
    private Integer delFlag;


}
