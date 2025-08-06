package com.pinai.enums;

import lombok.Getter;

/**
 * [呼叫类型枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum PagerHollerTypeEnum {

    放行("0", "放行"),
    呼叫("1", "呼叫");
    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    PagerHollerTypeEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

}
