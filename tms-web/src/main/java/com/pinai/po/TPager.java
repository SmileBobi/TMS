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
 * 呼叫器信息对象 t_pager
 * @author pinai
 * @date 2022-12-20
 * @NotNull  主要用在基本数据类型上(Int，Integer，Double)
 * @NotBlank 检查约束 (字符串) 是不是Null还有被Trim的长度是否大于0,只对字符串,且会去掉前后空格.
 * @NotEmpty 检查(集合)约束元素是否为NULL或者是EMPTY
 * JsonIgnore
 */
@Data
@Accessors(chain = true)
@TableName("t_pager")
public class TPager implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(groups = {Update.class},message = "ID不能为空")
    @ApiModelProperty(name = "id" , value = "$column.columnComment")
    private Long id;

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

    /** 区域名称(0--默认1--工位2--放置区3--未老化区4--已老化区5--充电区) */
    @ApiModelProperty(name = "areaName" , value = "区域名称(0--默认1--工位2--放置区3--未老化区4--已老化区5--充电区)")
    private String areaName;

    /** 当前任务的id */
    @ApiModelProperty(name = "produceType" , value = "当前任务的id")
    private String jobId;

    /** 点位id */
    @ApiModelProperty(name = "pointId" , value = "点位id")
    private String pointId;

    /** 二维码 */
    @ApiModelProperty(name = "qrCode" , value = "二维码")
    private String qrCode;

    /** 创建用户 */
    @ApiModelProperty(name = "createUser" , value = "创建用户")
    private String createUser;

    /** 更新用户 */
    @ApiModelProperty(name = "updateUser" , value = "更新用户")
    private String updateUser;

    /** 创建时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @TableField(fill = INSERT)
    @ApiModelProperty(name = "createTime" , value = "创建时间",hidden=true)
    private Date createTime;

    /** 修改时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @TableField(fill = INSERT_UPDATE)
    @ApiModelProperty(name = "updateTime" , value = "修改时间",hidden=true)
    private Date updateTime;

    /** 删除状态（0--未删除1--已删除） */
    @TableLogic
    @TableField(fill = INSERT)
    @JsonIgnore
    @ApiModelProperty(name = "delFlag" , value = "删除状态（0--未删除1--已删除）",hidden=true)
    private Integer delFlag;


}
