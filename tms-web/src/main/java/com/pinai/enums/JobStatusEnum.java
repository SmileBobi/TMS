package com.pinai.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * [区域枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum JobStatusEnum {

    执行中("10", "执行中"),
    队列中("00", "队列中"),
    已完成("60", "已完成"),
    已取消("80", "已取消"),
    创建失败("20", "创建失败"),
    RE_ROUTE_PLAN("12", "重新路径规划中"),
    PAUSED("70", "已暂停"),
    CANCELED("80", "已取消"),
    ERROR("90", "异常");
    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    JobStatusEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }
}
