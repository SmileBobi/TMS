package com.pinai.enums;

import lombok.Getter;

/**
 * [标记枚举]
 *
 * @author ljzhong
 * @date 2022/12/22/17:54
 */
public enum MarkEnum {

    TEST_COMPLETE("1", "测试完成"),
    HOT_COMPLETE("2", "吹热缩管2完成"),
    NO_AGED("3", "未老化"),
    AGED("4", "已老化");

    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    MarkEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }
}
