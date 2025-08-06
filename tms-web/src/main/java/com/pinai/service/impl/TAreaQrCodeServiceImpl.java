package com.pinai.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.constant.AreaCode;
import com.pinai.constant.HttpRequestUrl;
import com.pinai.enums.*;
import com.pinai.mapper.TAreaQrCodeMapper;
import com.pinai.po.TAreaQrCode;
import com.pinai.po.TAreaStorage;
import com.pinai.po.TJob;
import com.pinai.service.ITAreaQrCodeService;
import com.pinai.service.ITAreaStorageService;
import com.pinai.service.ITJobService;
import com.pinai.util.HttpUtil;
import io.netty.util.internal.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 区域二维码信息Service业务层处理
 *
 * @author pinai
 * @date 2022-12-08
 */
@Service
public class TAreaQrCodeServiceImpl extends ServiceImpl<TAreaQrCodeMapper, TAreaQrCode> implements ITAreaQrCodeService {
    @Resource
    private TAreaQrCodeMapper tAreaQrCodeMapper;
    @Resource
    private ITAreaStorageService tAreaStorageService;
    @Resource
    private ITJobService tJobService;

    /**
     * 查询区域二维码信息列表
     *
     * @param tAreaQrCode 区域二维码信息
     * @return 区域二维码信息
     */
    @Override
    public List<TAreaQrCode> selectTAreaQrCodeList(TAreaQrCode tAreaQrCode) {
        return tAreaQrCodeMapper.selectTAreaQrCodeList(tAreaQrCode);
    }

    /**
     * 根据区域点位Id和按钮获取AGV任务起始信息
     *
     * @param pointId    区域点位Id
     * @param hollerType 触发类型：呼叫/放行
     * @return
     */
    @Override
    public TJob getAgvJobStartEndInformation(int pointId, String hollerType) {
        if (PagerHollerTypeEnum.呼叫.getValue().equals(hollerType)) {
            // 呼叫
            return getHollerInformation(pointId);
        } else {
            // 放行
            return getPassInformation(pointId);
        }
    }

    /**
     * 根据区域点位Id获取呼叫信息
     *
     * @param pointId 区域点位Id
     * @return
     */
    private TJob getHollerInformation(int pointId) {
        TJob tJob = new TJob();
        if (ObjectUtils.isNotEmpty(pointId)) {
            // 获取当前工位货架信息
            TAreaStorage tAreaStorage = tAreaStorageService.getByPointId(pointId);
            switch (pointId) {
                case AreaCode.TEST:
                    // 判断测试工位有无货架,无货架，任务：就近搬运空货架至工位（就近放置区域权重：暂存区＞老化区）
                    if (ObjectUtils.isEmpty(tAreaStorage)) {
                        // 自定义就近放置区域权重 AreaCode.TEMPORARY_STORAGE_QR_CODE, AreaCode.AGED_QR_CODE
                        // 根据就近放置区域权重和货架状态获取就近的空货架
                        TAreaStorage tAreaStorageNearBy = getNearStorage(AreaCode.TEMPORARY_STORAGE_POINT_ID, AreaCode.AGED_POINT_ID, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue());
                        if (ObjectUtils.isNotEmpty(tAreaStorageNearBy)) {
                            // 当附近有空货架时，开启任务
                            tJob = initJobInformation(tJob,
                                    AreaEnum.测试工位.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.呼叫.getValue(),// 呼叫类型
                                    getAreaNameByPointId(tAreaStorageNearBy.getPointId().intValue()),//任务开始区域名称
                                    tAreaStorageNearBy.getPointId().toString(),// 任务开始搬运二维码
                                    AreaEnum.测试工位.getAreaName(),// 任务结束区域名称
                                    String.valueOf(pointId),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorageNearBy.getStorageId());// 货架编号
                        } else {
                            tJob = null;
                        }
                    } else {
                        tJob = null;
                    }
                    break;
                case AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_ONE:
                    // 吹热缩管1工位无货架，暂存区有产品/满产品货架且标识为测试完成的
                    // 查询暂存区区有没有有产品/满产品的货架
                    List<String> storageStatus = new ArrayList<>();
                    storageStatus.add(AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue());
                    List<TAreaStorage> list = tAreaStorageService.findListByQrCodeAndStorageStatus(AreaCode.TEMPORARY_STORAGE_POINT_ID, storageStatus, MarkEnum.TEST_COMPLETE.getValue());
                    if (ObjectUtils.isEmpty(tAreaStorage)) {
                        if (CollectionUtils.isNotEmpty(list)) {
                            // 开启任务：暂存区搬运有/满产品货架至呼叫工位
                            tJob = initJobInformation(tJob,
                                    AreaEnum.吹热缩管工位1.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.呼叫.getValue(),// 呼叫类型
                                    getAreaNameByPointId(list.get(0).getPointId().intValue()),//任务开始区域名称
                                    list.get(0).getPointId().toString(),// 任务开始搬运二维码
                                    AreaEnum.吹热缩管工位1.getAreaName(),// 任务结束区域名称
                                    String.valueOf(pointId),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    list.get(0).getStorageId());// 货架编号
                        } else {
                            tJob = null;
                        }
                    }
                    break;
                case AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_TWO:
                    // 吹热缩管2工位无货架
                    if (ObjectUtils.isEmpty(tAreaStorage)) {
                        // 查询暂存区有没有空货架（就近放置区域权重：暂存区＞老化区）
                        TAreaStorage tAreaStorageNearBy = getNearStorage(AreaCode.TEMPORARY_STORAGE_POINT_ID, AreaCode.AGED_POINT_ID, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue());
                        if (ObjectUtils.isNotEmpty(tAreaStorageNearBy)) {
                            // 开启任务：就近搬运空货架至工位
                            tJob = initJobInformation(tJob,
                                    AreaEnum.吹热缩管工位2.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.呼叫.getValue(),// 呼叫类型
                                    getAreaNameByPointId(tAreaStorageNearBy.getPointId().intValue()),//任务开始区域名称
                                    tAreaStorageNearBy.getPointId().toString(),// 任务开始搬运二维码
                                    AreaEnum.吹热缩管工位1.getAreaName(),// 任务结束区域名称
                                    String.valueOf(AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_ONE),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorageNearBy.getStorageId());// 货架编号
                        }
                    } else {
                        tJob = null;
                    }
                    break;
                case AreaCode.AGED:
                    // 查询已老化区是否有空货架
                    List<TAreaStorage> emptyStorageList = tAreaStorageService.findListByStorageStatusAndQrCodes(AreaCode.IS_AGED_POINT_ID, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue());
                    if (CollectionUtils.isEmpty(emptyStorageList)) {
                        // 查询已老化区的点位个数
                        int count = getCountByAreaName(AreaTypeEnum.已老化区.getValue());
                        // 说明已老化区无空货架
                        if (emptyStorageList.size() < count) {
                            // 说明已老化区域货架未满
                            // 任务：就近搬运空货架至已老化区（就近放置区权重：未老化区＞暂存区）
                            TAreaStorage tAreaStorageNearByQrcode = getNearStorage(AreaCode.NO_AGED_POINT_ID, AreaCode.TEMPORARY_STORAGE_POINT_ID, AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue());
                            // 开启任务：就近搬运空货架至老化区
                            List<Integer> jobEndQrcodeList = getEmptyPointIdList(emptyStorageList, AreaCode.IS_AGED_POINT_ID);
                            tJob = initJobInformation(tJob,
                                    AreaEnum.老化工位.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.呼叫.getValue(),// 呼叫类型
                                    getAreaNameByPointId(tAreaStorageNearByQrcode.getPointId().intValue()),//任务开始区域名称
                                    tAreaStorageNearByQrcode.getPointId().toString(),// 任务开始搬运二维码
                                    AreaEnum.未老化区.getAreaName(),// 任务结束区域名称
                                    jobEndQrcodeList.get(0).toString(),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorageNearByQrcode.getStorageId());// 货架编号
                        } else {
                            // 说明已老化区域货架已满
                            tJob = null;
                        }
                    } else {
                        // 说明已老化区有空货架
                        tJob = null;
                    }
                    break;
                case AreaCode.PACKAGED:
                    //包装工位无货架，暂存区有有产品/满产品货架
                    // 查询暂存区货架状态
                    List<String> areaStatus = new ArrayList<>();
                    areaStatus.add(AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue());
                    List<TAreaStorage> storageList = tAreaStorageService.findListByQrCodeAndStorageStatus(AreaCode.TEMPORARY_STORAGE_POINT_ID, areaStatus, MarkEnum.AGED.getValue());
                    if (ObjectUtils.isEmpty(tAreaStorage) && CollectionUtils.isNotEmpty(storageList)) {
                        // 开启任务：暂存区搬运有/满产品货架至包装工位
                        tJob = initJobInformation(tJob,
                                AreaEnum.包装工位.getAreaName(),// 触发工位
                                PagerHollerTypeEnum.呼叫.getValue(),// 呼叫类型
                                getAreaNameByPointId(storageList.get(0).getPointId().intValue()),//任务开始区域名称
                                storageList.get(0).getPointId().toString(),// 任务开始搬运二维码
                                AreaEnum.包装工位.getAreaName(),// 任务结束区域名称
                                tAreaStorage.getPointId().toString(),// 任务结束搬运二维码
                                JobWeightEnum.中.getLevel(),// 任务权重
                                storageList.get(0).getStorageId());// 货架编号
                    } else {
                        tJob = null;
                    }
                    break;
                default:
                    break;
            }
        }
        return ObjectUtils.isNotEmpty(tJob) ? tJob : null;
    }

    /**
     * 获取该区域内无货架的二维码list
     *
     * @param emptyStorageList
     * @param pointIds
     * @return
     */
    public List<Integer> getEmptyPointIdList(List<TAreaStorage> emptyStorageList, int[] pointIds) {
        List<Integer> list = new ArrayList<>();
        List<Long> noEmptyQrCodeList = emptyStorageList.stream().map(x -> x.getPointId()).collect(Collectors.toList());
        for (int pointId : pointIds) {
            if (!noEmptyQrCodeList.contains(Long.valueOf(pointId))) {
                list.add(pointId);
            }
        }
        return list;
    }

    /**
     * 根据区域点位Id获取放行信息
     *
     * @param pointId 区域点位Id
     * @return
     */
    private TJob getPassInformation(int pointId) {
        TJob tJob = new TJob();
        if (ObjectUtils.isNotEmpty(pointId)) {
            // 获当前工位货架信息
            TAreaStorage tAreaStorage = tAreaStorageService.getByPointId(pointId);
            // 查询暂存区的点位个数
            int count = getCountByAreaName(AreaTypeEnum.暂存区.getValue());
            // 查询目前暂存区摆放货架的情况
            List<TAreaStorage> storageList = tAreaStorageService.getListByPointIds(AreaCode.TEMPORARY_STORAGE_POINT_ID);
            switch (pointId) {
                case AreaCode.TEST:
                    // 当测试工位无货架
                    if (ObjectUtils.isEmpty(tAreaStorage)) {
                        tJob = null;
                    }
                    // 当测试工位有货架无产品
                    else if (AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue().equals(tAreaStorage.getStorageStatus())) {
                        if (storageList.size() < count) {
                            List<Integer> jobEndPointIdList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
                            if (CollectionUtils.isNotEmpty(jobEndPointIdList)) {
                                // 开启任务：空机器人至测试工位，搬运货架至暂存区
                                tJob = initJobInformation(tJob,
                                        AreaEnum.测试工位.getAreaName(),// 触发工位
                                        PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                        AreaEnum.测试工位.getAreaName(),//任务开始区域名称
                                        tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                        getAreaNameByPointId(jobEndPointIdList.get(0).intValue()),// 任务结束区域名称
                                        jobEndPointIdList.get(0).toString(),// 任务结束搬运二维码
                                        JobWeightEnum.中.getLevel(),// 任务权重
                                        tAreaStorage.getStorageId());// 货架编号
                            }
                        }
                    }
                    // 当测试工位有货架有产品/满产品
                    else {
                        // 获取热缩管1工位货架信息
                        TAreaStorage tAreaStorageRsg = tAreaStorageService.getByPointId(AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_ONE);
                        // 当热缩管1工位无货架
                        if (ObjectUtils.isEmpty(tAreaStorageRsg)) {
                            // 开启任务：空机器人至测试工位，搬运货架至吹热缩管1工位
                            tJob = initJobInformation(tJob,
                                    AreaEnum.测试工位.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                    AreaEnum.测试工位.getAreaName(),//任务开始区域名称
                                    tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                    AreaEnum.吹热缩管工位1.getAreaName(),// 任务结束区域名称
                                    String.valueOf(AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_ONE),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorage.getStorageId());// 货架编号
                        } else {
                            // 测试工位有货架有产品/满产品，热缩管1工位有货架
                            // 查询暂存区货架的状态。查询暂存区有没有无货架的状态，若list为空说明货架已满
                            if (storageList.size() < count) {
                                //  当storageList的数量小于暂存区点位的个数时说明暂存区货架未满
                                // 查询暂存区空点位的信息
                                List<Integer> jobEndPointIdList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
                                if (CollectionUtils.isNotEmpty(jobEndPointIdList)) {
                                    // 此时开启任务：空机器人至测试工位，搬运货架至暂存区
                                    tJob = initJobInformation(tJob,
                                            AreaEnum.测试工位.getAreaName(),// 触发工位
                                            PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                            AreaEnum.测试工位.getAreaName(),//任务开始区域名称
                                            tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                            getAreaNameByPointId(jobEndPointIdList.get(0)),// 任务结束区域名称
                                            jobEndPointIdList.get(0).toString(),// 任务结束搬运二维码
                                            JobWeightEnum.中.getLevel(),// 任务权重
                                            tAreaStorage.getStorageId());// 货架编号
                                }
                            } else {
                                tJob = null;
                            }
                        }
                    }
                    break;
                case AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_ONE:
                    // 吹热缩管1工位有货架无产品,
                    // 获取就近货架未满的暂存区
                    if (storageList.size() < count && !ObjectUtils.isEmpty(tAreaStorage) && AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue().equals(tAreaStorage.getStorageStatus())) {
                        // 查询暂存区空点位的信息
                        List<Integer> jobEndPointIdList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
                        if (CollectionUtils.isNotEmpty(jobEndPointIdList)) {
                            // 开启任务：空机器人至吹热缩管1工位，搬运货架至暂存区
                            tJob = initJobInformation(tJob,
                                    AreaEnum.吹热缩管工位1.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                    AreaEnum.吹热缩管工位1.getAreaName(),//任务开始区域名称
                                    tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                    getAreaNameByPointId(jobEndPointIdList.get(0)),// 任务结束区域名称
                                    jobEndPointIdList.get(0).toString(),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorage.getStorageId());// 货架编号
                        }
                    } else {
                        tJob = null;
                    }
                    break;
                case AreaCode.BLOWING_HEAT_SHRINKABLE_MOLD_TWO:
                    //吹热缩管2工位有货架有产品/满产品，
                    if (!ObjectUtils.isEmpty(tAreaStorage) && AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue().equals(tAreaStorage.getStorageStatus())) {
                        // 老化车间未老化放置区有空区域
                        // 查询未老化车间点位得个数
                        int wlhCount = getCountByAreaName(AreaTypeEnum.未老化区.getValue());
                        // 查询未老化区摆放货架的情况
                        List<TAreaStorage> wlhStorageList = tAreaStorageService.getListByPointIds(AreaCode.NO_AGED_POINT_ID);
                        if (wlhStorageList.size() < wlhCount) {
                            // 查询未老化区空点位的信息
                            List<Integer> jobEndPointIdList = getEmptyPointIdList(wlhStorageList, AreaCode.NO_AGED_POINT_ID);
                            if (CollectionUtils.isNotEmpty(jobEndPointIdList)) {
                                // 开启任务：空机器人至吹热缩管2工位，搬运货架至老化车间未老化放置区
                                tJob = initJobInformation(tJob,
                                        AreaEnum.吹热缩管工位2.getAreaName(),// 触发工位
                                        PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                        AreaEnum.吹热缩管工位2.getAreaName(),//任务开始区域名称
                                        tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                        getAreaNameByPointId(jobEndPointIdList.get(0)),// 任务结束区域名称
                                        jobEndPointIdList.get(0).toString(),// 任务结束搬运二维码
                                        JobWeightEnum.最高.getLevel(),// 任务权重
                                        tAreaStorage.getStorageId());// 货架编号
                            }
                        } else {
                            // 老化车间老化放置区货架已满
                            tJob = null;
                        }
                    } else {
                        // 吹热缩管2工位无货架、吹热缩管2工位有货架无产品
                        tJob = null;
                    }
                    break;
                case AreaCode.AGED:
                    // 查询已老化区点位得个数
                    int ylhCount = getCountByAreaName(AreaTypeEnum.已老化区.getValue());
                    // 查询已老化区摆放货架的情况
//                    List<TAreaStorage> ylhStorageList = tAreaStorageService.getListByPointIds(AreaCode.IS_AGED_POINT_ID);
                    // 已老化区货架上有产品/满产品，包装工位无货架,
                    List<String> areaStorageStatus = new ArrayList<>();
                    areaStorageStatus.add(AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue());
                    List<TAreaStorage> shelvesList = tAreaStorageService.findListByQrCodeAndStorageStatus(AreaCode.IS_AGED_POINT_ID, areaStorageStatus, MarkEnum.AGED.getValue());
                    // 查询包装工位上有没有货架
                    tAreaStorage = tAreaStorageService.getByPointId(AreaCode.PACKAGED);
                    if (CollectionUtils.isNotEmpty(shelvesList)) {
                        if (ObjectUtils.isEmpty(tAreaStorage.getStorageStatus())) {
                            // 包装工位无货架 开启任务：空机器人至老化车间，搬运已老化区有产品/满产品货架至包装工位
                            tJob = initJobInformation(tJob,
                                    AreaEnum.老化工位.getAreaName(),// 触发工位
                                    PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                    AreaEnum.已老化区.getAreaName(),//任务开始区域名称
                                    shelvesList.get(0).getPointId().toString(),// 任务开始搬运二维码
                                    getAreaNameByPointId(tAreaStorage.getPointId().intValue()),// 任务结束区域名称
                                    tAreaStorage.getPointId().toString(),// 任务结束搬运二维码
                                    JobWeightEnum.中.getLevel(),// 任务权重
                                    tAreaStorage.getStorageId());// 货架编号
                        } else {
                            // 查询已老化区有产品的货架
                            List<String> areaStatus = new ArrayList<>();
                            areaStatus.add(AreaStorageStatusEnum.SHELVES_GOODS_NOT_FULL.getValue());
                            List<TAreaStorage> shelveList = tAreaStorageService.findListByQrCodeAndStorageStatus(AreaCode.IS_AGED_POINT_ID, areaStatus, MarkEnum.AGED.getValue());
                            if (storageList.size() < count) {
                                //  暂存区货架未满
                                // 查询暂存区空点位的信息
                                List<Integer> noShelvesList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
                                if (CollectionUtils.isNotEmpty(noShelvesList)) {
                                    // 开启任务：空机器人至老化车间，搬运已老化区有产品/满产品货架至包装放置区
                                    tJob = initJobInformation(tJob,
                                            AreaEnum.老化工位.getAreaName(),// 触发工位
                                            PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                            AreaEnum.已老化区.getAreaName(),//任务开始区域名称
                                            shelveList.get(0).getPointId().toString(),// 任务开始搬运二维码
                                            getAreaNameByPointId(noShelvesList.get(0)),// 任务结束区域名称
                                            noShelvesList.get(0).toString(),// 任务结束搬运二维码
                                            JobWeightEnum.中.getLevel(),// 任务权重
                                            shelveList.get(0).getStorageId());// 货架编号
                                }
                            } else {
                                // 暂存区货架已满
                                tJob = null;
                            }
                        }

                    } else {
                        // 货架上无货
                        tJob = null;
                    }
                    break;
                case AreaCode.PACKAGED:
                    // 包装工位有货架无产品
                    if (AreaStorageStatusEnum.NO_GOODS_WITH_SHELVES.getValue().equals(tAreaStorage.getStorageStatus())) {
                        if (storageList.size() < count) {
                            // 获取就近货架未满的暂存区
                            // 查询暂存区空点位的信息
                            List<Integer> noShelvesList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
                            if (CollectionUtils.isNotEmpty(noShelvesList)) {
                                // 开启任务：空机器人至包装工位，搬运货架至放置区
                                tJob = initJobInformation(tJob,
                                        AreaEnum.包装工位.getAreaName(),// 触发工位
                                        PagerHollerTypeEnum.放行.getValue(),// 呼叫类型
                                        AreaEnum.包装工位.getAreaName(),//任务开始区域名称
                                        tAreaStorage.getPointId().toString(),// 任务开始搬运二维码
                                        getAreaNameByPointId(noShelvesList.get(0)),// 任务结束区域名称
                                        noShelvesList.get(0).toString(),// 任务结束搬运二维码
                                        JobWeightEnum.中.getLevel(),// 任务权重
                                        tAreaStorage.getStorageId());// 货架编号
                            }
                        }
                    } else {
                        // 包装工位无货架、包装工位有货架有产品/满产品
                        tJob = null;
                    }
                    break;
                default:
                    break;
            }
        }
        return ObjectUtils.isNotEmpty(tJob) ? tJob : null;
    }

    /**
     * 根据就近放置区权重和货架状态获取所需要的就近货架
     *
     * @param pointIdA
     * @param pointIdB
     * @param storageStatus
     * @return
     */
    private TAreaStorage getNearStorage(int[] pointIdA, int[] pointIdB, String storageStatus) {
        List<TAreaStorage> tAreaStorageList = tAreaStorageService.findListByStorageStatusAndQrCodes(pointIdA, storageStatus);
        if (CollectionUtils.isEmpty(tAreaStorageList)) {
            tAreaStorageList = tAreaStorageService.findListByStorageStatusAndQrCodes(pointIdB, storageStatus);
        }
        return CollectionUtils.isNotEmpty(tAreaStorageList) ? tAreaStorageList.get(0) : null;
    }


    /**
     * 初始化任务
     *
     * @param tJob            tJob
     * @param touchOffStation 触发工位
     * @param hollerType      呼叫类型。0:放行，1:呼叫
     * @param startArea       任务开始区域名称
     * @param startQrCode     任务开始搬运二维码
     * @param endArea         任务结束区域名称
     * @param endQrCode       任务结束搬运二维码
     * @param jobWeight       任务权重 (0-3，权重0位最高级)
     * @param storageId       货架编号
     * @return
     */
    private TJob initJobInformation(TJob tJob, String touchOffStation, String hollerType, String startArea, String startQrCode, String endArea, String endQrCode, String jobWeight, String storageId) {
        tJob.setTouchOffStation(touchOffStation);
        tJob.setHollerType(hollerType);
        tJob.setStartArea(startArea);
        tJob.setEndArea(endArea);
        tJob.setStartQrCode(startQrCode);
        tJob.setEndQrCode(endQrCode);
        tJob.setJobWeight(jobWeight);
        tJob.setStorageId(storageId);
        tJob.setJobStatus(JobStatusEnum.队列中.getValue());
        tJob.setCreateTime(new Date());
        return tJob;
    }

    /**
     * 根据点位id获取信息
     *
     * @param pointId
     * @return
     */
    @Override
    public TAreaQrCode getOneByPointId(int pointId) {
        LambdaQueryWrapper<TAreaQrCode> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TAreaQrCode::getPointId, pointId);
        return super.getOne(queryWrapper);
    }

    /**
     * 根据点位id/二维码地址获取区域名称
     *
     * @param pointId
     * @return
     */
    @Override
    public String getAreaNameByPointId(int pointId) {
        String areaName = "";
        TAreaQrCode tAreaQrCode = getOneByPointId(pointId);
        if (ObjectUtils.isNotEmpty(tAreaQrCode)) {
            if (!StringUtil.isNullOrEmpty(tAreaQrCode.getProduceType()) && !StringUtil.isNullOrEmpty(tAreaQrCode.getAreaName())) {
                areaName = ProduceTypeEnum.getName(tAreaQrCode.getProduceType()) + AreaTypeEnum.getName(tAreaQrCode.getAreaName());
            } else {
                areaName = AreaTypeEnum.getName(tAreaQrCode.getAreaName());
            }
        }
        return areaName;
    }

    @Override
    public int getCountByAreaName(String value) {
        LambdaQueryWrapper<TAreaQrCode> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TAreaQrCode::getAreaName, value);
        return super.list(queryWrapper).size();
    }

    @Override
    public String moveStorageAndUpdateStorage(String ip, TJob tJob, String mark, String status, String touchOffStation) {
        String taskId = "";
        // 查询暂存区的点位个数
        int count = getCountByAreaName(AreaTypeEnum.暂存区.getValue());
        // 查询目前暂存区摆放货架的情况
        List<TAreaStorage> storageList = tAreaStorageService.getListByPointIds(AreaCode.TEMPORARY_STORAGE_POINT_ID);
        if (storageList.size() < count) {
            List<Integer> jobEndPointIdList = getEmptyPointIdList(storageList, AreaCode.TEMPORARY_STORAGE_POINT_ID);
            TJob tNewJob = new TJob()
                    .setJobStatus(JobStatusEnum.队列中.getValue())
                    .setJobWeight(JobWeightEnum.最高.getLevel())
                    .setPagerIp(ip).setCreateTime(new Date())
                    .setHollerType(PagerHollerTypeEnum.放行.getValue())
                    .setStartQrCode(tJob.getEndQrCode())
                    .setEndQrCode(jobEndPointIdList.get(0).toString())
                    .setEndArea(getAreaNameByPointId(jobEndPointIdList.get(0)))
                    .setTouchOffStation(touchOffStation)
                    .setStorageId(tJob.getStorageId());
            //  调用rcs接口创建任务HttpUtil
            JSONObject jsonObjectNew = new JSONObject();
            // shelfId---货架编号
            // transferType---搬运类型
            // destination---目的地点
            JSONObject jsonDataNew = jsonObjectNew.fluentPut("shelfId", tJob.getStorageId()).fluentPut("transferType", "01").
                    fluentPut("destination", tJob.getEndQrCode()).fluentPut("orderId", UUID.randomUUID().toString()).fluentPut("priority", tJob.getJobWeight());
            String dataNew = HttpUtil.httpPost(HttpRequestUrl.ipUrl + HttpRequestUrl.agvTaskReceiveApi, jsonDataNew);
            JSONObject dataObject = JSON.parseObject(dataNew);
            boolean successNew = (Boolean) dataObject.get("success");
            if (successNew) {
                String dataMessage = String.valueOf(dataObject.get("data"));
                JSONObject objectTask = JSON.parseObject(dataMessage);
                taskId = String.valueOf(objectTask.get("taskId"));
                tNewJob.setJobId(taskId);
                tJobService.save(tNewJob);
                // 更新标识
                tAreaStorageService.updateStorage(tJob.getStorageId(), mark,
                        status, Long.valueOf(jobEndPointIdList.get(0)), tNewJob.getEndArea());
            }
        }
        return taskId;
    }
}
