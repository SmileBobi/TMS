package com.pinai.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * [任务权重枚举类]
 *
 * @author ljzhong
 * @date 2022/12/22/16:27
 */
public enum JobWeightEnum {

    最低("1", "最低"),
    低("3", "低"),
    中("5", "中"),
    高("7", "高"),
    最高("9", "最高");
    @Getter
    private final String level; // 等级
    @Getter
    private final String levelName;// 等级名称

    JobWeightEnum(String level, String levelName) {
        this.level = level;
        this.levelName = levelName;
    }

}
