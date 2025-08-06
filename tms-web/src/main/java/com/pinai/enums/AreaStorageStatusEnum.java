package com.pinai.enums;

import lombok.Getter;

/**
 * [货架状态]
 *
 * @author ljzhong
 * @date 2022/12/22/17:54
 */
public enum AreaStorageStatusEnum {

    SHELVES_GOODS_NOT_FULL("1", "有货架有货"),
    NO_GOODS_WITH_SHELVES("2", "有货架无货"),
    NO_SHELVES("3", "无货架");

    @Getter
    private final String value; // 值
    @Getter
    private final String name;// 名称

    AreaStorageStatusEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }
}
