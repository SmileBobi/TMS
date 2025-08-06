package com.pinai.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TPoints;


/**
 * 点位二维码关系Service接口
 * 
 * @author pinai
 * @date 2023-02-06
 */
public interface ITPointsService extends IService<TPoints>
{
    /**
     * 查询点位二维码关系列表
     * 
     * @param tPoints 点位二维码关系
     * @return 点位二维码关系集合
     */
    List<TPoints> selectTPointsList(TPoints tPoints);

    TPoints findOneByQrCode(String qrCode);
}
