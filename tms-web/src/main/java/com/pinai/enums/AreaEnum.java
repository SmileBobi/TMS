package com.pinai.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * [区域枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum AreaEnum {
    测试工位("测试工位"),
    吹热缩管工位1("吹热缩管工位1"),
    吹热缩管工位2("吹热缩管工位2"),
    包装工位("包装工位"),
    老化工位("老化工位"),
    暂存区("暂存区"),
    未老化区("未老化区"),
    已老化区("已老化区"),
    ;
    @Getter
    private final String areaName;//区域名称

    AreaEnum(String areaName) {
        this.areaName = areaName;
    }
}
