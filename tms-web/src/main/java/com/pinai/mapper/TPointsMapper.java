package com.pinai.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TPoints;
import org.apache.ibatis.annotations.Mapper;


/**
 * 点位二维码关系Mapper接口
 * 
 * @author pinai
 * @date 2023-02-06
 */
@Mapper
public interface TPointsMapper extends BaseMapper<TPoints>
{
    /**
     * 查询点位二维码关系列表
     * 
     * @param tPoints 点位二维码关系
     * @return 点位二维码关系集合
     */
    List<TPoints> selectTPointsList(TPoints tPoints);
}
