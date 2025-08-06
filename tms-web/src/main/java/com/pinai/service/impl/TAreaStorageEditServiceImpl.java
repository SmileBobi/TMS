package com.pinai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.mapper.TAreaStorageEditMapper;
import com.pinai.po.TAreaStorageEdit;
import com.pinai.service.ITAreaStorageEditService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 货架状态修改记录Service业务层处理
 *
 * @author pinai
 * @date 2023-02-15
 */
@Service
public class TAreaStorageEditServiceImpl extends ServiceImpl<TAreaStorageEditMapper, TAreaStorageEdit> implements ITAreaStorageEditService {
    @Resource
    private TAreaStorageEditMapper tAreaStorageEditMapper;

    /**
     * 查询货架状态修改记录列表
     *
     * @param tAreaStorageEdit 货架状态修改记录
     * @return 货架状态修改记录
     */
    @Override
    public List<TAreaStorageEdit> selectTAreaStorageEditList(TAreaStorageEdit tAreaStorageEdit) {
        return tAreaStorageEditMapper.selectTAreaStorageEditList(tAreaStorageEdit);
    }
}
