package com.pinai.controller;

import java.util.List;
import java.util.Arrays;

import com.github.pagehelper.PageHelper;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.TAreaStorageEdit;
import com.pinai.service.ITAreaStorageEditService;
import com.pinai.util.ConvertUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;


/**
 * 货架状态修改记录
 *
 * @author pinai
 * @date 2023-02-15
 */
@Api(tags = "货架状态修改记录管理")
@RestController
@RequestMapping("/system/areaStorageEdit")
public class TAreaStorageEditController extends BaseController {

    @Resource
    private ITAreaStorageEditService tAreaStorageEditService;

    /**
     * 新增货架状态修改记录信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加货架状态修改记录", notes = "作者：pinai")
    public Result<TAreaStorageEdit> addSave(@RequestBody @Validated(Insert.class) TAreaStorageEdit tAreaStorageEdit) {
        Result<TAreaStorageEdit> result = new Result<>();

        if (tAreaStorageEditService.save(tAreaStorageEdit)) {
            return result.success("添加成功");
        } else {
            return result.error("添加失败！");
        }
    }


    /**
     * 编辑货架状态修改记录信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑货架状态修改记录", notes = "作者：pinai")
    public Result<TAreaStorageEdit> edit(@RequestBody @Validated(Update.class) TAreaStorageEdit tAreaStorageEdit) {
        Result<TAreaStorageEdit> result = new Result<>();
        if (tAreaStorageEditService.updateById(tAreaStorageEdit)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除货架状态修改记录,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TAreaStorageEdit> delete(String ids) {
        Result<TAreaStorageEdit> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tAreaStorageEditService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据货架状态修改记录Id查询货架状态修改记录信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "货架状态修改记录id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询货架状态修改记录", notes = "作者：pinai")
    public Result<TAreaStorageEdit> getUserById(@PathVariable("id") long id) {
        Result<TAreaStorageEdit> result = new Result<>();
        TAreaStorageEdit tAreaStorageEdit = tAreaStorageEditService.getById(id);
        if (null != tAreaStorageEdit) {
            result.success("获取数据成功", tAreaStorageEdit);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询货架状态修改记录列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询货架状态修改记录列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TAreaStorageEdit tAreaStorageEdit, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TAreaStorageEdit> list = tAreaStorageEditService.selectTAreaStorageEditList(tAreaStorageEdit);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
