package com.pinai.controller;

import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Update;
import com.pinai.po.TArea;
import com.pinai.po.TPoint;
import com.pinai.service.ITPointService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TPointVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 点位信息
 *
 * @author pinai
 * @date 2022-12-08
 */
@Api(tags = "点位信息管理")
@RestController
@RequestMapping("/point")
public class TPointController extends BaseController {

    @Resource
    private ITPointService tPointService;
    @Resource
    private BeanConvertHelper beanConvertHelper;

    /**
     * 新增点位信息信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加点位信息", notes = "作者：pinai")
    public Result<String> addSave(@RequestBody TPointVo tPoint) {
        List<TPoint> allPoint = tPointService.list();
        Map<Long, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allPoint)) {
            map = allPoint.stream().collect(Collectors.toMap(TPoint::getPointId, TPoint::getId, (entity1, entity2) -> entity1));
        }
        Result<String> result = new Result<>();
        List<TPoint> list = beanConvertHelper.convertList(tPoint.getResult(), TPoint.class);
        for (TPoint point : list) {
            if (map.containsKey(point.getPointId())) {
                point.setId(map.get(point.getPointId()));
                tPointService.updateById(point);
            } else {
                tPointService.save(point);
            }
        }
        return result.success("添加成功");
    }


    /**
     * 编辑点位信息信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑点位信息", notes = "作者：pinai")
    public Result<TPoint> edit(@RequestBody @Validated(Update.class) TPoint tPoint) {
        Result<TPoint> result = new Result<>();
        if (tPointService.updateById(tPoint)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除点位信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TPoint> delete(String ids) {
        Result<TPoint> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tPointService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据点位信息Id查询点位信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "点位信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询点位信息", notes = "作者：pinai")
    public Result<TPoint> getUserById(@PathVariable("id") long id) {
        Result<TPoint> result = new Result<>();
        TPoint tPoint = tPointService.getById(id);
        if (null != tPoint) {
            result.success("获取数据成功", tPoint);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询点位信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询点位信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TPoint tPoint, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TPoint> list = tPointService.selectTPointList(tPoint);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }

    /**
     * 获取所有点位信息
     */
    @PostMapping("/getAllPoint")
    @ApiOperation(value = "获取所有点位信息", notes = "作者：pinai")
    public Result<List<TPoint>> getAllPoint() {
        Result<List<TPoint>> result = new Result<>();
        List<TPoint> list = tPointService.list();
        if (CollectionUtils.isNotEmpty(list)) {
            result.success("获取数据成功", list);
        } else {
            result.error("获取数据失败");
        }
        return result;
    }
}
