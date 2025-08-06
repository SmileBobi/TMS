package com.pinai.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.enums.JobStatusEnum;
import com.pinai.model.Update;
import com.pinai.po.TAreaQrCode;
import com.pinai.po.TJob;
import com.pinai.po.TPoints;
import com.pinai.service.ITAreaQrCodeService;
import com.pinai.service.ITJobService;
import com.pinai.service.ITPointsService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TAreaQrCodeVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 区域二维码信息
 *
 * @author pinai
 * @date 2022-12-08
 */
@Api(tags = "区域二维码信息管理")
@RestController
@RequestMapping("/areaQrCode")
public class TAreaQrCodeController extends BaseController {

    @Resource
    private ITAreaQrCodeService tAreaQrCodeService;
    @Resource
    private ITJobService tJobService;
    @Resource
    private ITPointsService tPointsService;
    @Resource
    private BeanConvertHelper beanConvertHelper;

    /**
     * 新增/更新区域二维码信息
     */
    @PostMapping("/addOrUpdate")
    @ApiOperation(value = "添加或更新多个区域二维码信息", notes = "作者：pinai")
    public Result<String> addSave(@RequestBody List<TAreaQrCodeVo> tAreaQrCode) {
        List<TAreaQrCode> allArea = tAreaQrCodeService.list();
        Map<String, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allArea)) {
            map = allArea.stream().collect(Collectors.toMap(TAreaQrCode::getQrCode, TAreaQrCode::getId, (entity1, entity2) -> entity1));
        }
        Result<String> result = new Result<>();
        List<TAreaQrCode> list = beanConvertHelper.convertList(tAreaQrCode, TAreaQrCode.class);
        for (TAreaQrCode areaQrCode : list) {
            TPoints tPoints = tPointsService.findOneByQrCode(areaQrCode.getQrCode());
            if (ObjectUtils.isEmpty(tPoints)) {
                return result.error("二维码不存在，添加失败！");
            } else {
                areaQrCode.setPointId(tPoints.getId().toString());
            }
            if (map.containsKey(areaQrCode.getQrCode())) {
                areaQrCode.setId(map.get(areaQrCode.getId()));
                tAreaQrCodeService.updateById(areaQrCode);
            } else {
                tAreaQrCodeService.save(areaQrCode);
            }
        }
        return result.success("添加成功");
    }

    /**
     * 编辑区域二维码信息信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑区域二维码信息", notes = "作者：pinai")
    public Result<TAreaQrCode> edit(@RequestBody @Validated(Update.class) TAreaQrCode tAreaQrCode) {
        Result<TAreaQrCode> result = new Result<>();
        TPoints tPoints = tPointsService.findOneByQrCode(tAreaQrCode.getQrCode());
        if (ObjectUtils.isEmpty(tPoints)) {
            return result.error("二维码不存在，更新失败！");
        } else {
            tAreaQrCode.setPointId(tPoints.getId().toString());
        }
        if (tAreaQrCodeService.updateById(tAreaQrCode)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除区域二维码接口
     */
    @DeleteMapping("/deleteByQrCode")
    @ApiOperation(value = "根据二维码删除信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "codes", value = "二维码", required = true, dataType = "String")
    public List<Result<TAreaQrCode>> deleteByQrCode(String codes) {
        List<Result<TAreaQrCode>> resultList = new ArrayList<>();
        String[] qrCodes = ConvertUtil.toStringArray(codes);
        for (String qrCode : qrCodes) {
            Result<TAreaQrCode> result = new Result<>();
            LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
            // 执行中和队列中的任务
            List<String> jobStatus = new ArrayList<>();
            jobStatus.add(JobStatusEnum.执行中.getValue());
            jobStatus.add(JobStatusEnum.队列中.getValue());
            queryWrapper.in(TJob::getJobStatus, jobStatus);
            queryWrapper.and(wrapper -> {
                wrapper.eq(TJob::getStartQrCode, qrCode);
                wrapper.or().eq(TJob::getEndQrCode, qrCode);
            });
            if (tJobService.count(queryWrapper) < 1) {
                LambdaQueryWrapper<TAreaQrCode> queryWrapperTAreaQrCode = Wrappers.lambdaQuery();
                queryWrapperTAreaQrCode.eq(TAreaQrCode::getQrCode, qrCode);
                TAreaQrCode tAreaQrCode = tAreaQrCodeService.getOne(queryWrapperTAreaQrCode);
                if (tAreaQrCodeService.removeById(tAreaQrCode)) {
                    result.success(qrCode + "删除成功");
                } else {
                    result.error("删除失败");
                }
            } else {
                result.error("该二维码有执行中/队列中的任务，不可删除！");

            }
            resultList.add(result);
        }
        return resultList;
    }


    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除区域二维码信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TAreaQrCode> delete(String ids) {
        Result<TAreaQrCode> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tAreaQrCodeService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据区域二维码信息Id查询区域二维码信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "区域二维码信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询区域二维码信息", notes = "作者：pinai")
    public Result<TAreaQrCode> getUserById(@PathVariable("id") long id) {
        Result<TAreaQrCode> result = new Result<>();
        TAreaQrCode tAreaQrCode = tAreaQrCodeService.getById(id);
        if (null != tAreaQrCode) {
            result.success("获取数据成功", tAreaQrCode);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询区域二维码信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询区域二维码信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TAreaQrCode tAreaQrCode, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TAreaQrCode> list = tAreaQrCodeService.selectTAreaQrCodeList(tAreaQrCode);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
