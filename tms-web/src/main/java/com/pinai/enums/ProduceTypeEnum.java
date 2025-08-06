package com.pinai.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * [工序类型枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum ProduceTypeEnum {

    测试("0", "测试"),
    吹热缩管("1", "吹热缩管"),
    老化("2", "老化"),
    包装("3", "包装"),
    充电("4", "充电");
    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    ProduceTypeEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    public static String getName(String value) {
        if (value == null) {
            return "";
        }
        for (ProduceTypeEnum type : ProduceTypeEnum.values()) {
            if (Objects.equals(type.getValue(), value)) {
                return type.getName();
            }
        }
        return "";
    }

}
