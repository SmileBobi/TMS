package com.pinai.constant;

/**
 * [RCS接口请求路径]
 *
 * @author ljzhong
 * @date 2023/03/01/10:10
 */
public class HttpRequestUrl {

    /**
     * ip端口访问地址
     */
    public static final String ipUrl = "http://192.168.200.12:8099";
    /**
     * ip端口访问地址
     */
//    public static final String ipUrl = "http://192.168.3.17:8099";

    /**
     * 下发任务接口地址
     */
    public static final String agvTaskReceiveApi = "/api/task/agvTaskReceive";

    /**
     * 暂停任务接口地址
     */
    public static final String stopTaskApi = "/api/task/stopTask";

    /**
     * 取消任务接口地址
     */
    public static final String cancelTaskApi = "/api/task/cancelTask";

    /**
     * 任务查询接口地址
     */
    public static final String taskQueryApi = "/api/task/taskQuery";

}
