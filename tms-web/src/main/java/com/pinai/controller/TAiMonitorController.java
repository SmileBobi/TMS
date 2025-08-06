package com.pinai.controller;

import java.util.List;
import java.util.Arrays;

import com.github.pagehelper.PageHelper;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.TAiMonitor;
import com.pinai.service.ITAiMonitorService;
import com.pinai.util.ConvertUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;


/**
 * AI监测
 *
 * @author pinai
 * @date 2023-02-27
 */
@Api(tags = "AI监测管理")
@RestController
@RequestMapping("/system/aiMonitor")
public class TAiMonitorController extends BaseController {

    @Resource
    private ITAiMonitorService tAiMonitorService;

    /**
     * 新增AI监测信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加AI监测", notes = "作者：pinai")
    public Result<TAiMonitor> addSave(@RequestBody @Validated(Insert.class) TAiMonitor tAiMonitor) {
        Result<TAiMonitor> result = new Result<>();
        if (tAiMonitorService.save(tAiMonitor)) {
            return result.success("添加成功");
        } else {
            return result.error("添加失败！");
        }
    }


    /**
     * 编辑AI监测信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑AI监测", notes = "作者：pinai")
    public Result<TAiMonitor> edit(@RequestBody @Validated(Update.class) TAiMonitor tAiMonitor) {
        Result<TAiMonitor> result = new Result<>();
        if (tAiMonitorService.updateById(tAiMonitor)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除AI监测,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TAiMonitor> delete(String ids) {
        Result<TAiMonitor> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tAiMonitorService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据AI监测Id查询AI监测信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "AI监测id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询AI监测", notes = "作者：pinai")
    public Result<TAiMonitor> getUserById(@PathVariable("id") long id) {
        Result<TAiMonitor> result = new Result<>();
        TAiMonitor tAiMonitor = tAiMonitorService.getById(id);
        if (null != tAiMonitor) {
            result.success("获取数据成功", tAiMonitor);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询AI监测列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询AI监测列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TAiMonitor tAiMonitor, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TAiMonitor> list = tAiMonitorService.selectTAiMonitorList(tAiMonitor);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
