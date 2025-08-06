package com.pinai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.mapper.TPagerMapper;
import com.pinai.po.TPager;
import com.pinai.service.ITPagerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 呼叫器信息Service业务层处理
 *
 * @author pinai
 * @date 2022-12-20
 */
@Service
public class TPagerServiceImpl extends ServiceImpl<TPagerMapper, TPager> implements ITPagerService {
    @Resource
    private TPagerMapper tPagerMapper;

    /**
     * 查询呼叫器信息列表
     *
     * @param tPager 呼叫器信息
     * @return 呼叫器信息
     */
    @Override
    public List<TPager> selectTPagerList(TPager tPager) {
        return tPagerMapper.selectTPagerList(tPager);
    }

    @Override
    public TPager getOneByIp(String ip) {
        LambdaQueryWrapper<TPager> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(TPager::getPagerIp, ip);
        return tPagerMapper.selectOne(lambdaQueryWrapper);
    }
}
