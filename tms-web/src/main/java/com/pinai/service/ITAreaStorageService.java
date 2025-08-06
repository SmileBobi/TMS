package com.pinai.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TAreaStorage;


/**
 * 区域货架状态信息Service接口
 *
 * @author pinai
 * @date 2022-12-08
 */
public interface ITAreaStorageService extends IService<TAreaStorage> {
    /**
     * 查询区域货架状态信息列表
     *
     * @param tAreaStorage 区域货架状态信息
     * @return 区域货架状态信息集合
     */
    List<TAreaStorage> selectTAreaStorageList(TAreaStorage tAreaStorage);

    /**
     * 根据点位id获取货架状态
     * @param pointId
     * @return
     */
    TAreaStorage getByPointId(int pointId);

    /**
     * 根据区域编码和货架状态获取list
     * @param areaCode
     * @param storageStatus 单个状态
     * @return
     */
    List<TAreaStorage> findListByStorageStatusAndAreaCode(String areaCode, String storageStatus);

    /**
     * 根据点位id和货架状态获取list
     * @param pointId 点位id
     * @param storageStatus 单个状态
     * @return
     */
    List<TAreaStorage> findListByStorageStatusAndQrCodes(int[] pointId, String storageStatus);

    /**
     * 根据点位id和货架状态获取list
     * @param pointId 点位id
     * @param storageStatus 多个状态
     * @param mark 标识
     * @return
     */
    List<TAreaStorage> findListByQrCodeAndStorageStatus(int[] pointId, List<String> storageStatus, String mark);

    /**
     * 根据货架编码获取
     * @param storageId
     * @return
     */
    TAreaStorage geOneByStorageId(String storageId);

    /**
     * 根据点位id获取所有的信息
     * @param pointIds
     * @return
     */
    List<TAreaStorage> getListByPointIds(int[] pointIds);

    /**
     * 更新货架状态信息
     * @param storageId 货架编码
     * @param mark 标记
     * @param status 货架状态
     * @param pointId 点位id
     * @param areaName 区域名称
     */
    Boolean updateStorage(String storageId, String mark, String status, Long pointId, String areaName);

}
