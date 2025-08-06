package com.pinai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TPager;

import java.util.List;


/**
 * 呼叫器信息Service接口
 *
 * @author pinai
 * @date 2022-12-20
 */
public interface ITPagerService extends IService<TPager> {
    /**
     * 查询呼叫器信息列表
     *
     * @param tPager 呼叫器信息
     * @return 呼叫器信息集合
     */
    List<TPager> selectTPagerList(TPager tPager);

    /**
     * 根据ip地址查找呼叫器
     *
     * @param ip
     * @return
     */
    TPager getOneByIp(String ip);
}
