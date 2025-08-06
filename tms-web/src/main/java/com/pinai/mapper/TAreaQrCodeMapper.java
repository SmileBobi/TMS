package com.pinai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.po.TAreaQrCode;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 区域二维码信息Mapper接口
 * 
 * @author pinai
 * @date 2022-12-08
 */
@Mapper
public interface TAreaQrCodeMapper extends BaseMapper<TAreaQrCode>
{
    /**
     * 查询区域二维码信息列表
     * 
     * @param tAreaQrCode 区域二维码信息
     * @return 区域二维码信息集合
     */
    List<TAreaQrCode> selectTAreaQrCodeList(TAreaQrCode tAreaQrCode);
}
