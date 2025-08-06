package com.pinai.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TPoint;


/**
 * 点位信息Service接口
 *
 * @author pinai
 * @date 2022-12-08
 */
public interface ITPointService extends IService<TPoint> {
    /**
     * 查询点位信息列表
     *
     * @param tPoint 点位信息
     * @return 点位信息集合
     */
    List<TPoint> selectTPointList(TPoint tPoint);

    /**
     * 根据点位id获取ai点位信息
     *
     * @param pointId
     * @return
     */
    TPoint getByPointId(Long pointId);
}
