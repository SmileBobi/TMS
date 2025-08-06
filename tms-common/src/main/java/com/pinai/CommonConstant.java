package com.pinai;

/**
 * @author zhxk
 */
public interface CommonConstant {
    /**
     /**
     * 结果编码。
     * 10000 失败 <br/>
     * 20000 成功 <br/>
     * 40000 权限不足/资源不存在(客户端问题) <br/>
     * 40301  用户不存在/密码错误
     * 40302  越权访问
     * 40303  token验证失败
     * 40304  账号冻结
     * 40305  账户锁定 <br/>
     * 50000 执行错误（服务端问题） <br/>
     */
    public static final Integer STATUS_10000 = 10000;
    public static final Integer STATUS_20000 = 20000;
    public static final Integer STATUS_40000 = 40000;
    public static final Integer STATUS_40301 = 40301;
    public static final Integer STATUS_40302 = 40302;
    public static final Integer STATUS_40303 = 40303;
    public static final Integer STATUS_40304 = 40304;
    public static final Integer STATUS_40305 = 40305;
    public static final Integer STATUS_50000 = 50000;

    public static final String INPUT_DATA="input";
    public static final String OUTPUT_DATA="output";

    /**
     * 连接管理（DIRECT直连  TCP协议  HTTP协议)
     */
    public static final String DIRECT ="DIRECT";
    public static final String TCP ="TCP";
    public static final String HTTP ="HTTP";

    /**
     * 接口状态 （1：启用 2：禁用）
     */
    public static final String ENABLE = "1";
    public static final String DISABLE = "2";

    /**
     * 服务类型 1数据接收服务  2数据拉取服务
     */
    public static final String ACCEPT="1";
    public static final String PULL="2";
}
