package com.pinai.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
/**
 * 点位二维码关系对象 t_points
 * @author pinai
 * @date 2023-02-06
 * @NotNull  主要用在基本数据类型上(Int，Integer，Double)
 * @NotBlank 检查约束 (字符串) 是不是Null还有被Trim的长度是否大于0,只对字符串,且会去掉前后空格.
 * @NotEmpty 检查(集合)约束元素是否为NULL或者是EMPTY
 * JsonIgnore
 */
@Data
@Accessors(chain = true)
@TableName("t_points")
public class TPoints implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 地图坐标点id */
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(groups = {Update.class},message = "ID不能为空")
    @ApiModelProperty(name = "id" , value = "地图坐标点id")
    private Long id;

    /** 地图id */
    @ApiModelProperty(name = "mapId" , value = "地图id")
    @NotNull(groups = {Insert.class},message = "地图id不能为空")
    private Long mapId;

    /** 单元格Y坐标 */
    @ApiModelProperty(name = "y" , value = "单元格Y坐标")
    private Long y;

    /** 单元格X坐标 */
    @ApiModelProperty(name = "x" , value = "单元格X坐标")
    private Long x;

    /** 矩形的长度（X轴） */
    @ApiModelProperty(name = "length" , value = "矩形的长度（X轴）")
        private Long length;

    /** 矩形的宽度（y轴） */
    @ApiModelProperty(name = "width" , value = "矩形的宽度（y轴）")
        private Long width;

    /** 货仓实际横坐标 */
    @ApiModelProperty(name = "houseX" , value = "货仓实际横坐标")
    private Long houseX;

    /** 货仓实际纵坐标 */
    @ApiModelProperty(name = "houseY" , value = "货仓实际纵坐标")
    private Long houseY;

    /** 二维码序列号 */
    @ApiModelProperty(name = "qrCode" , value = "二维码序列号")
    private String qrCode;

    /** 0101:AGV单元格，0102:AGV存储区，0103:AGV充电区，0104:AGV障碍区，0301：非地图单元格 */
    @ApiModelProperty(name = "type" , value = "0101:AGV单元格，0102:AGV存储区，0103:AGV充电区，0104:AGV障碍区，0301：非地图单元格")
    private String type;

    /** 00：空闲，01：已占用，04：障碍物，05：预占用 */
    @ApiModelProperty(name = "state" , value = "00：空闲，01：已占用，04：障碍物，05：预占用")
    private String state;

    /** 二维码的方向以16进制表示4个方向，北(上)：1，南（下）：2，西（左）：4，东（右）：8，可以有多个方向，四个值可以随意相加组合 */
    @ApiModelProperty(name = "direction" , value = "二维码的方向以16进制表示4个方向，北(上)：1，南（下）：2，西（左）：4，东（右）：8，可以有多个方向，四个值可以随意相加组合")
        private Long direction;


}
