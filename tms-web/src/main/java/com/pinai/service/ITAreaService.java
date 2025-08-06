package com.pinai.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TArea;

import java.util.List;

/**
 * 区域信息Service接口
 * 
 * @author pinai
 * @date 2022-12-08
 */
public interface ITAreaService extends IService<TArea>
{
    /**
     * 查询区域信息列表
     * 
     * @param tArea 区域信息
     * @return 区域信息集合
     */
    List<TArea> selectTAreaList(TArea tArea);
}
