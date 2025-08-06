package com.pinai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.mapper.TAreaMapper;
import com.pinai.po.TArea;
import com.pinai.service.ITAreaService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
/**
 * 区域信息Service业务层处理
 * 
 * @author pinai
 * @date 2022-12-08
 */
@Service
public class TAreaServiceImpl extends ServiceImpl<TAreaMapper, TArea> implements ITAreaService
{
    @Resource
    private TAreaMapper tAreaMapper;

    /**
     * 查询区域信息列表
     * 
     * @param tArea 区域信息
     * @return 区域信息
     */
    @Override
    public List<TArea> selectTAreaList(TArea tArea)
    {
        return tAreaMapper.selectTAreaList(tArea);
    }
}
