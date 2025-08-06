package com.pinai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.mapper.TAreaStorageMapper;
import com.pinai.po.TAreaStorage;
import com.pinai.service.ITAreaStorageService;
import io.netty.util.internal.StringUtil;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 区域货架状态信息Service业务层处理
 *
 * @author pinai
 * @date 2022-12-08
 */
@Service
public class TAreaStorageServiceImpl extends ServiceImpl<TAreaStorageMapper, TAreaStorage> implements ITAreaStorageService {
    @Resource
    private TAreaStorageMapper tAreaStorageMapper;

    /**
     * 查询区域货架状态信息列表
     *
     * @param tAreaStorage 区域货架状态信息
     * @return 区域货架状态信息
     */
    @Override
    public List<TAreaStorage> selectTAreaStorageList(TAreaStorage tAreaStorage) {
        return tAreaStorageMapper.selectTAreaStorageList(tAreaStorage);
    }

    @Override
    public TAreaStorage getByPointId(int pointId) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(TAreaStorage::getPointId, pointId);
        return tAreaStorageMapper.selectOne(lambdaQueryWrapper);
    }

    @Override
    public List<TAreaStorage> findListByStorageStatusAndAreaCode(String areaCode, String storageStatus) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(TAreaStorage::getStorageStatus, storageStatus);
        lambdaQueryWrapper.eq(TAreaStorage::getAreaCode, areaCode);
        return tAreaStorageMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public List<TAreaStorage> findListByStorageStatusAndQrCodes(int[] pointId, String storageStatus) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(TAreaStorage::getStorageStatus, storageStatus);
        List<Integer> idList = new ArrayList<>();
        for (int id : pointId) {
            idList.add(id);
        }
        lambdaQueryWrapper.in(TAreaStorage::getPointId, idList);
        return tAreaStorageMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public List<TAreaStorage> findListByQrCodeAndStorageStatus(int[] pointId, List<String> storageStatus, String mark) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        List<Integer> idList = new ArrayList<>();
        for (int id : pointId) {
            idList.add(id);
        }
        lambdaQueryWrapper.in(TAreaStorage::getPointId, idList);
        lambdaQueryWrapper.in(TAreaStorage::getStorageStatus, storageStatus);
        if (!StringUtil.isNullOrEmpty(mark)) {
            lambdaQueryWrapper.eq(TAreaStorage::getMark, mark);
        }
        return tAreaStorageMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public TAreaStorage geOneByStorageId(String storageId) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(TAreaStorage::getStorageId, storageId);
        return super.getOne(lambdaQueryWrapper);
    }

    @Override
    public List<TAreaStorage> getListByPointIds(int[] pointIds) {
        LambdaQueryWrapper<TAreaStorage> lambdaQueryWrapper = Wrappers.lambdaQuery();
        List<Integer> idList = new ArrayList<>();
        for (int id : pointIds) {
            idList.add(id);
        }
        lambdaQueryWrapper.in(TAreaStorage::getPointId, idList);
        return super.list(lambdaQueryWrapper);
    }

    @Override
    public Boolean updateStorage(String storageId, String mark, String status, Long pointId, String areaName) {
        LambdaUpdateWrapper<TAreaStorage> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(TAreaStorage::getStorageId, storageId);
        updateWrapper.set(TAreaStorage::getMark, mark);
        updateWrapper.set(TAreaStorage::getStorageStatus, status);
        updateWrapper.set(TAreaStorage::getPointId, pointId);
        updateWrapper.set(TAreaStorage::getAreaName, areaName);
        return super.update(updateWrapper);
    }
}
