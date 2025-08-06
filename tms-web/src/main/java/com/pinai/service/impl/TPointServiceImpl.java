package com.pinai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;
import com.pinai.mapper.TPointMapper;
import com.pinai.po.TPoint;
import com.pinai.service.ITPointService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;

/**
 * 点位信息Service业务层处理
 *
 * @author pinai
 * @date 2022-12-08
 */
@Service
public class TPointServiceImpl extends ServiceImpl<TPointMapper, TPoint> implements ITPointService {
    @Resource
    private TPointMapper tPointMapper;

    /**
     * 查询点位信息列表
     *
     * @param tPoint 点位信息
     * @return 点位信息
     */
    @Override
    public List<TPoint> selectTPointList(TPoint tPoint) {
        return tPointMapper.selectTPointList(tPoint);
    }

    /**
     * 根据点位id获取ai点位信息
     *
     * @param pointId
     * @return
     */
    @Override
    public TPoint getByPointId(Long pointId) {
        LambdaQueryWrapper<TPoint> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TPoint::getPointId, pointId);
        return super.getOne(queryWrapper);
    }
}
