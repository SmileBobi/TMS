package com.pinai.constant;

/**
 * [呼叫器地址常量类]
 *
 * @author ljzhong
 * @date 2022/12/19/14:35
 */
public class PagerIpAddress {
    /**
     * 测试工位呼叫器ip地址
     */
    public static final String TEST_HOST = "192.168.210.32";
//    public static final String TEST_HOST = "192.168.3.19";

    /**
     * 测试工位呼叫器端口号
     */
    public static final int TEST_PORT = 9009;

    /**
     * 吹热缩管1工位呼叫器ip地址
     */
    public static final String CRSG_ONE_HOST = "192.168.210.32";

    /**
     * 吹热缩管1工位呼叫器端口号
     */
    public static final int CRSG_ONE_PORT = 9009;

    /**
     * 吹热缩管2工位呼叫器ip地址
     */
    public static final String CRSG_TWO_HOST = "192.168.210.32";

    /**
     * 吹热缩管2工位呼叫器端口号
     */
    public static final int CRSG_TWO_PORT = 9009;

    /**
     * 老化呼叫器ip地址
     */
    public static final String AGE_HOST = "192.168.210.32";

    /**
     * 老化呼叫器端口号
     */
    public static final int AGE_PORT = 9009;

    /**
     * 包装工位呼叫器ip地址
     */
    public static final String PACKEAGE_HOST = "192.168.210.32";

    /**
     * 包装工位呼叫器端口号
     */
    public static final int PACKEAGE_PORT = 9009;

    /**
     * 吹热缩管2工位点位id
     */
    public static final int BLOWING_HEAT_SHRINKABLE_MOLD_TWO = 7295;

    /**
     * 老化点位id(暂时没有工位)
     */
    public static final int AGED = 10203;

    /**
     * 包装工位点位id
     */
    public static final int PACKAGED = 7421;

    /**
     * 暂存区二维码id
     */
    public static final int[] TEMPORARY_STORAGE_POINT_ID = {7034, 7053, 7072, 7091, 7110, 7129};


    /**
     * 老化区二维码id
     */
    public static final int[] AGED_POINT_ID = {7131, 7132, 7133, 7134, 7135, 7136, 7137, 7138};

    /**
     * 未老化区二维码id
     */
    public static final int[] NO_AGED_POINT_ID = {7131, 7132, 7133, 7134};

    /**
     * 已老化区二维码id
     */
    public static final int[] IS_AGED_POINT_ID = {7135, 7136, 7137, 7138};

}
