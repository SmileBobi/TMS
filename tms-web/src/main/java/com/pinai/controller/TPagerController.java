package com.pinai.controller;

import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.TPager;
import com.pinai.service.ITPagerService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TPagerVo;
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
 * 呼叫器信息
 *
 * @author pinai
 * @date 2022-12-20
 */
@Api(tags = "呼叫器信息管理")
@RestController
@RequestMapping("/pager")
public class TPagerController extends BaseController {

    @Resource
    private ITPagerService tPagerService;
    @Resource
    private BeanConvertHelper beanConvertHelper;

    /**
     * 新增呼叫器信息信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加呼叫器信息", notes = "作者：pinai")
    public Result<String> addSave(@RequestBody @Validated(Insert.class) List<TPagerVo> tPager) {
        List<TPager> allPager = tPagerService.list();
        Map<String, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allPager)) {
            map = allPager.stream().collect(Collectors.toMap(TPager::getPagerId, TPager::getId, (entity1, entity2) -> entity1));
        }
        Result<String> result = new Result<>();
        List<TPager> list = beanConvertHelper.convertList(tPager, TPager.class);
        for (TPager pager : list) {
            if (map.containsKey(pager.getPagerId())) {
                pager.setId(map.get(pager.getPagerId()));
                tPagerService.updateById(pager);
            } else {
                tPagerService.save(pager);
            }
        }
        return result.success("添加成功");
    }


    /**
     * 编辑呼叫器信息信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑呼叫器信息", notes = "作者：pinai")
    public Result<TPager> edit(@RequestBody @Validated(Update.class) TPager tPager) {
        Result<TPager> result = new Result<>();
        if (tPagerService.updateById(tPager)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除呼叫器信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TPager> delete(String ids) {
        Result<TPager> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tPagerService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据呼叫器信息Id查询呼叫器信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "呼叫器信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询呼叫器信息", notes = "作者：pinai")
    public Result<TPager> getUserById(@PathVariable("id") long id) {
        Result<TPager> result = new Result<>();
        TPager tPager = tPagerService.getById(id);
        if (null != tPager) {
            result.success("获取数据成功", tPager);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询呼叫器信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询呼叫器信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TPager tPager, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TPager> list = tPagerService.selectTPagerList(tPager);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
