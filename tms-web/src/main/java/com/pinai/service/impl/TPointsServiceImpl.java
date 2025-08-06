package com.pinai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.mapper.TPointsMapper;
import com.pinai.po.TPoints;
import com.pinai.service.ITPointsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;

/**
 * 点位二维码关系Service业务层处理
 *
 * @author pinai
 * @date 2023-02-06
 */
@Service
public class TPointsServiceImpl extends ServiceImpl<TPointsMapper, TPoints> implements ITPointsService {
    @Resource
    private TPointsMapper tPointsMapper;

    /**
     * 查询点位二维码关系列表
     *
     * @param tPoints 点位二维码关系
     * @return 点位二维码关系
     */
    @Override
    public List<TPoints> selectTPointsList(TPoints tPoints) {
        return tPointsMapper.selectTPointsList(tPoints);
    }

    @Override
    public TPoints findOneByQrCode(String qrCode) {
        LambdaQueryWrapper<TPoints> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TPoints::getQrCode, qrCode);
        return tPointsMapper.selectOne(queryWrapper);
    }
}
