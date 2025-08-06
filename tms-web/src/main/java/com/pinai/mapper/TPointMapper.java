package com.pinai.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.pinai.po.TPoint;


/**
 * 点位信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-08
 */
@Mapper
public interface TPointMapper extends BaseMapper<TPoint>
{
    /**
     * 查询点位信息列表
     * 
     * @param tPoint 点位信息
     * @return 点位信息集合
     */
    List<TPoint> selectTPointList(TPoint tPoint);
}
