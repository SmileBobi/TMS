package com.pinai.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Update;
import com.pinai.po.TArea;
import com.pinai.po.TAreaQrCode;
import com.pinai.po.TAreaStorage;
import com.pinai.service.ITAreaQrCodeService;
import com.pinai.service.ITAreaService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TAreaVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 区域信息
 *
 * @author pinai
 * @date 2022-12-08
 */
@Api(tags = "区域信息管理")
@RestController
@RequestMapping("/area")
public class TAreaController extends BaseController {

    @Resource
    private ITAreaService tAreaService;

    @Resource
    private ITAreaQrCodeService tAreaQrCodeService;
    @Resource
    private BeanConvertHelper beanConvertHelper;

    /**
     * 新增区域信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加区域信息", notes = "作者：pinai")
    public Result<String> addSave(@RequestBody List<TAreaVo> tArea) {
        List<TArea> allArea = tAreaService.list();
        Map<String, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allArea)) {
            map = allArea.stream().collect(Collectors.toMap(TArea::getAreaCode, TArea::getId, (entity1, entity2) -> entity1));
        }
        Result<String> result = new Result<>();
        List<TArea> list = beanConvertHelper.convertList(tArea, TArea.class);
        for (TArea area : list) {
            if (map.containsKey(area.getAreaCode())) {
                area.setId(map.get(area.getId()));
                tAreaService.updateById(area);
            } else {
                tAreaService.save(area);
            }
        }
        return result.success("添加成功");
    }


    /**
     * 编辑区域信息信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑区域信息", notes = "作者：pinai")
    public Result<TArea> edit(@RequestBody @Validated(Update.class) TArea tArea) {
        Result<TArea> result = new Result<>();
        if (tAreaService.updateById(tArea)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除区域接口
     */
    @DeleteMapping("/deleteByAreaCode")
    @ApiOperation(value = "根据区域编码删除区域信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "codes", value = "区域编码", required = true, dataType = "String")
    public List<Result<TArea>> deleteByAreaCode(String codes) {
        List<Result<TArea>> resultList = new ArrayList<>();
        String[] areaCodes = ConvertUtil.toStringArray(codes);
        for (String areaCode : areaCodes) {
            Result<TArea> result = new Result<>();
            LambdaQueryWrapper<TAreaQrCode> queryWrapper = Wrappers.lambdaQuery();
            queryWrapper.eq(TAreaQrCode::getAreaCode, areaCode);
            if (tAreaQrCodeService.count(queryWrapper) < 1) {
                LambdaQueryWrapper<TArea> queryWrapperTArea = Wrappers.lambdaQuery();
                queryWrapperTArea.eq(TArea::getAreaCode, areaCode);
                TArea tArea = tAreaService.getOne(queryWrapperTArea);
                if (tAreaService.removeById(tArea)) {
                    result.success(areaCode + "删除成功");
                } else {
                    result.error("删除失败");
                }
            } else {
                result.error("该区域已绑定二维码，不可删除！");

            }
            resultList.add(result);
        }
        return resultList;
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除区域信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TArea> delete(String ids) {
        Result<TArea> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tAreaService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据区域信息Id查询区域信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "区域信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询区域信息", notes = "作者：pinai")
    public Result<TArea> getUserById(@PathVariable("id") long id) {
        Result<TArea> result = new Result<>();
        TArea tArea = tAreaService.getById(id);
        if (null != tArea) {
            result.success("获取数据成功", tArea);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 根据区域编码查询区域信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getByAreaCode/{areaCode}")
    @ApiImplicitParam(paramType = "path", name = "areaCode", value = "区域编码", required = true, dataType = "Long")
    @ApiOperation(value = "根据区域编码查询区域信息", notes = "作者：pinai")
    public Result<TArea> getByAreaCode(@PathVariable("areaCode") String areaCode) {
        Result<TArea> result = new Result<>();
        LambdaQueryWrapper<TArea> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TArea::getAreaCode, areaCode);
        TArea tArea = tAreaService.getOne(queryWrapper);
        if (null != tArea) {
            result.success("获取数据成功", tArea);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询区域信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询区域信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TArea tArea, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TArea> list = tAreaService.selectTAreaList(tArea);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }

    /**
     * 获取所有区域信息
     */
    @PostMapping("/getAllArea")
    @ApiOperation(value = "获取所有区域信息", notes = "作者：pinai")
    public Result<List<TArea>> getAllArea() {
        Result<List<TArea>> result = new Result<>();
        List<TArea> list = tAreaService.list();
        if (CollectionUtils.isNotEmpty(list)) {
            result.success("获取数据成功",list);
        } else {
            result.error("获取数据失败");
        }
        return result;
    }

}
