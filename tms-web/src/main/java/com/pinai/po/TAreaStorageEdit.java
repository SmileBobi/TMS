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
 * 货架状态修改记录对象 t_area_storage_edit
 * @author pinai
 * @date 2023-02-15
 * @NotNull  主要用在基本数据类型上(Int，Integer，Double)
 * @NotBlank 检查约束 (字符串) 是不是Null还有被Trim的长度是否大于0,只对字符串,且会去掉前后空格.
 * @NotEmpty 检查(集合)约束元素是否为NULL或者是EMPTY
 * JsonIgnore
 */
@Data
@Accessors(chain = true)
@TableName("t_area_storage_edit")
public class TAreaStorageEdit implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(groups = {Update.class},message = "ID不能为空")
    @ApiModelProperty(name = "id" , value = "主键")
    private Long id;

    /** 货架编码 */
    @ApiModelProperty(name = "storageId" , value = "货架编码")
    private String storageId;

    /** 修改前货架状态(货架状态 1:有货,2:无货) */
    @ApiModelProperty(name = "beforeStatus" , value = "修改前货架状态(货架状态 1:有货,2:无货)")
    private String beforeStatus;

    /** 修改后货架状态(货架状态 1:有货,2:无货) */
    @ApiModelProperty(name = "afterStatus" , value = "修改后货架状态(货架状态 1:有货,2:无货)")
    private String afterStatus;

    /** 标识修改前 */
    @ApiModelProperty(name = "beforeMark" , value = "标识修改前")
    private String beforeMark;

    /** 标识修改后 */
    @ApiModelProperty(name = "afterMark" , value = "标识修改后")
    private String afterMark;

    /** 二维码地址修改前 */
    @ApiModelProperty(name = "beforeQrCode" , value = "二维码地址修改前")
    private Long beforePointId;

    /** 二维码地址修改后 */
    @ApiModelProperty(name = "afterQrCode" , value = "二维码地址修改后")
    private Long afterPointId;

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
