package com.pinai.controller;

import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.enums.AreaTypeEnum;
import com.pinai.enums.ProduceTypeEnum;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.*;
import com.pinai.service.ITAreaQrCodeService;
import com.pinai.service.ITAreaStorageEditService;
import com.pinai.service.ITAreaStorageService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TAreaStorageVo;
import io.netty.util.internal.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 区域货架状态信息
 *
 * @author pinai
 * @date 2022-12-08
 */
@Api(tags = "货架状态信息管理")
@RestController
@RequestMapping("/areaStorage")
public class TAreaStorageController extends BaseController {

    @Resource
    private ITAreaStorageService tAreaStorageService;
    @Resource
    private ITAreaQrCodeService tAreaQrCodeService;
    @Resource
    private ITAreaStorageEditService tAreaStorageEditService;
    @Resource
    private BeanConvertHelper beanConvertHelper;

    /**
     * 新增区域货架状态信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加区域货架状态信息", notes = "作者：pinai")
    public Result<String> addSave(@RequestBody @Validated(Insert.class) List<TAreaStorageVo> tAreaStorageVo) {
        List<TAreaStorage> allArea = tAreaStorageService.list();
        Map<String, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allArea)) {
            map = allArea.stream().collect(Collectors.toMap(TAreaStorage::getStorageId, TAreaStorage::getId, (entity1, entity2) -> entity1));
        }
        Result<String> result = new Result<>();
        String msg = "";
        List<TAreaStorage> list = beanConvertHelper.convertList(tAreaStorageVo, TAreaStorage.class);
        for (TAreaStorage areaStorage : list) {
            TAreaStorage tAreaStorage = beanConvertHelper.convert(areaStorage, TAreaStorage.class);
            String areaName = tAreaQrCodeService.getAreaNameByPointId(tAreaStorage.getPointId().intValue());
            if (!StringUtil.isNullOrEmpty(areaName)) {
                areaStorage.setAreaName(areaName);
                if (map.containsKey(areaStorage.getStorageId())) {
                    msg = "该货架已存在，无需重复新增！";
                } else {
                    tAreaStorageService.save(areaStorage);
                    msg = "添加成功!";
                }
            } else {
                msg = "二维码地址输入错误！";
            }
        }
        if (msg.equals("添加成功!")) {
            return result.success(msg);
        }
        return result.error(msg);

    }

    /**
     * 修改货架状态信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑区域货架状态信息", notes = "作者：pinai")
    public Result<TAreaStorage> edit(@RequestBody @Validated(Update.class) TAreaStorageVo tAreaStorage) {
        // 查询旧的信息
        TAreaStorage tAreaStorageOld = tAreaStorageService.geOneByStorageId(tAreaStorage.getStorageId());
        Result<TAreaStorage> result = new Result<>();
        String areaName = tAreaQrCodeService.getAreaNameByPointId(tAreaStorage.getPointId().intValue());
        if (StringUtil.isNullOrEmpty(areaName)) {
            return result.error("二维码输入错误！");
        }
        // 新增修改记录
        TAreaStorageEdit tAreaStorageEdit = new TAreaStorageEdit().setStorageId(tAreaStorageOld.getStorageId())
                .setBeforeMark(tAreaStorageOld.getMark()).setBeforePointId(tAreaStorageOld.getPointId())
                .setBeforeStatus(tAreaStorageOld.getStorageStatus()).setAfterMark(tAreaStorage.getMark())
                .setAfterPointId(tAreaStorage.getPointId()).setAfterStatus(tAreaStorage.getStorageStatus());

        tAreaStorageOld.setStorageStatus(tAreaStorage.getStorageStatus());
        tAreaStorageOld.setMark(tAreaStorage.getMark());
        tAreaStorageOld.setPointId(tAreaStorage.getPointId());
        tAreaStorageOld.setAreaName(areaName);
        // 修改原货架信息 并 新增该货架修改记录
        if (tAreaStorageService.updateById(tAreaStorageOld) && tAreaStorageEditService.save(tAreaStorageEdit)) {
            return result.success("修改成功");
        } else {
            return result.error("修改失败");
        }
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除区域货架状态信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TAreaStorage> delete(String ids) {
        Result<TAreaStorage> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tAreaStorageService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据区域货架状态信息Id查询区域货架状态信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "区域货架状态信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询区域货架状态信息", notes = "作者：pinai")
    public Result<TAreaStorage> getUserById(@PathVariable("id") long id) {
        Result<TAreaStorage> result = new Result<>();
        TAreaStorage tAreaStorage = tAreaStorageService.getById(id);
        if (null != tAreaStorage) {
            result.success("获取数据成功", tAreaStorage);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询区域货架状态信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询区域货架状态信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TAreaStorage tAreaStorage, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TAreaStorage> list = tAreaStorageService.selectTAreaStorageList(tAreaStorage);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }

    /**
     * 获取所有区域货架状态信息
     */
    @PostMapping("/getAllAreaStorage")
    @ApiOperation(value = "获取所有区域货架状态信息", notes = "作者：pinai")
    public Result<List<TAreaStorage>> getAllAreaStorage() {
        Result<List<TAreaStorage>> result = new Result<>();
        List<TAreaStorage> list = tAreaStorageService.list();
        if (CollectionUtils.isNotEmpty(list)) {
            result.success("获取数据成功", list);
        } else {
            result.error("获取数据失败");
        }
        return result;
    }

    /**
     * 根据二维码地址获取所在区域
     */
    @GetMapping("/getAreaName/{pointId}")
    @ApiOperation(value = "根据二维码地址获取所在区域", notes = "作者：pinai")
    public Result<String> getAreaName(@PathVariable("pointId") int pointId) {
        Result<String> result = new Result<>();
        String areaName = tAreaQrCodeService.getAreaNameByPointId(pointId);
        if (!StringUtil.isNullOrEmpty(areaName)) {
            result.success("获取数据成功", areaName);
        } else {
            result.error("获取数据失败,该二维码地址不存在！");
        }
        return result;
    }

}
