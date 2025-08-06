package com.pinai.controller;

import java.util.List;
import java.util.Arrays;
import com.github.pagehelper.PageHelper;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.TPoints;
import com.pinai.service.ITPointsService;
import com.pinai.util.ConvertUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import javax.annotation.Resource;


/**
 * 点位二维码关系
 * 
 * @author pinai
 * @date 2023-02-06
 */
@Api(tags= "点位二维码关系管理")
@RestController
@RequestMapping("/points")
public class TPointsController extends BaseController
{

    @Resource
    private ITPointsService tPointsService;

    /**
     * 新增点位二维码关系信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加点位二维码关系", notes = "作者：pinai")
    public Result<TPoints> addSave(@RequestBody @Validated(Insert.class)TPoints tPoints)
    {
        Result<TPoints> result =new Result<>();

        if (tPointsService.save(tPoints)) {
            return result.success("添加成功");
        }else {
            return result.error("添加失败！");
        }
    }


    /**
     * 编辑点位二维码关系信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑点位二维码关系", notes = "作者：pinai")
    public Result<TPoints> edit(@RequestBody @Validated(Update.class)TPoints tPoints)
    {
        Result<TPoints> result =new Result<>();
        if(tPointsService.updateById(tPoints)){
            return result.success("更新成功");
        }else{
            return result.error("更新失败");
        }
    }
    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除点位二维码关系,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType="query", name = "ids", value = "对象id", required = true, dataType = "String")
    public  Result<TPoints> delete(String ids){
        Result<TPoints> result =new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if(tPointsService.removeByIds(Arrays.asList(userIds))){
            return result.success("删除成功");
        }else{
            return result.error("删除失败");
        }
    }
    /**
     * 根据点位二维码关系Id查询点位二维码关系信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType="path", name = "id", value = "点位二维码关系id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询点位二维码关系", notes = "作者：pinai")
    public Result<TPoints> getUserById(@PathVariable("id") long id){
        Result<TPoints> result =new Result<>();
        TPoints tPoints=tPointsService.getById(id);
        if(null!=tPoints){
            result.success("获取数据成功",tPoints);
        }else{
            result.error("查询的对象不存在");
        }
        return result;
    }
    /**
     * 查询点位二维码关系列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询点位二维码关系列表",notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum",  value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TPoints tPoints, @RequestParam(value="pageNum",defaultValue="1")int pageNum, @RequestParam(value="pageSize",defaultValue="10")int pageSize)
    {
        PageHelper.startPage(pageNum, pageSize);
        List<TPoints> list = tPointsService.selectTPointsList(tPoints);
        Result<PaginateData> result =new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
