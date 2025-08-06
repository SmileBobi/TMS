package com.pinai.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * [区域类型枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum AreaTypeEnum {

    默认("0", "默认"),
    工位("1", "工位"),
    暂存区("2", "暂存区"),
    未老化区("3", "未老化区"),
    已老化区("4", "已老化区"),
    充电区("5", "充电区");
    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    AreaTypeEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    public static String getName(String value) {
        if (value == null) {
            return "";
        }
        for (AreaTypeEnum type : AreaTypeEnum.values()) {
            if (Objects.equals(type.getValue(), value)) {
                return type.getName();
            }
        }
        return "";
    }

}
