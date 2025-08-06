package com.pinai.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.po.TAreaQrCode;
import com.pinai.po.TAreaStorage;
import com.pinai.po.TJob;


/**
 * 区域二维码信息Service接口
 *
 * @author pinai
 * @date 2022-12-08
 */
public interface ITAreaQrCodeService extends IService<TAreaQrCode> {
    /**
     * 查询区域二维码信息列表
     *
     * @param tAreaQrCode 区域二维码信息
     * @return 区域二维码信息集合
     */
    List<TAreaQrCode> selectTAreaQrCodeList(TAreaQrCode tAreaQrCode);

    /**
     * 根据区域点位Id和按钮获取AGV任务起始信息
     *
     * @param pointId    区域点位Id
     * @param hollerType 触发类型：呼叫/放行
     * @return
     */
    TJob getAgvJobStartEndInformation(int pointId, String hollerType);

    /**
     * 根据点位id获取信息
     *
     * @param pointId
     * @return
     */
    TAreaQrCode getOneByPointId(int pointId);

    /**
     * 根据点位id/二维码地址获取区域名称
     *
     * @param pointId
     * @return
     */
    String getAreaNameByPointId(int pointId);

    /**
     * 根据区域名称获取点位个数
     *
     * @param value
     * @return
     */
    int getCountByAreaName(String value);

    /**
     * 异常处理-----搬运该货架至放置区，优先级最高;更新标识，状态修改为空货架
     *
     * @param ip 呼叫器ip
     * @param tJob 上个任务信息
     * @param mark 标价
     * @param status 货架状态
     * @param touchOffStation 触发工位
     */
    String moveStorageAndUpdateStorage(String ip, TJob tJob, String mark, String status,String touchOffStation);

    /**
     * 获取该区域内无货架的二维码list
     *
     * @param emptyStorageList
     * @param pointIds
     * @return
     */
    List<Integer> getEmptyPointIdList(List<TAreaStorage> emptyStorageList, int[] pointIds);

}
