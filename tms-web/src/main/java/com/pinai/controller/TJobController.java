package com.pinai.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import com.pinai.BaseController;
import com.pinai.PaginateData;
import com.pinai.Result;
import com.pinai.enums.JobStatusEnum;
import com.pinai.model.Insert;
import com.pinai.model.Update;
import com.pinai.po.TAreaStorage;
import com.pinai.po.TJob;
import com.pinai.service.ITJobService;
import com.pinai.util.BeanConvertHelper;
import com.pinai.util.ConvertUtil;
import com.pinai.vo.TJobVo;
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
 * 任务信息
 *
 * @author pinai
 * @date 2022-12-19
 */
@Api(tags = "任务信息管理")
@RestController
@RequestMapping("/job")
public class TJobController extends BaseController {

    @Resource
    private ITJobService tJobService;

    @Resource
    private BeanConvertHelper beanConvertHelper;


    /**
     * 新增任务信息
     */
    @PostMapping("/add")
    @ApiOperation(value = "添加任务信息", notes = "作者：pinai")
    public Result<TJob> addSave(@RequestBody @Validated(Insert.class) TJobVo tJobVo) {
        Result<TJob> result = new Result<>();
        TJob tJob = beanConvertHelper.convert(tJobVo, TJob.class);
        LambdaQueryWrapper<TJob> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(TJob::getTouchOffStation, tJob.getTouchOffStation());
        // 排除执行中和队列中的任务
        List<String> jobStatus = new ArrayList<>();
        jobStatus.add(JobStatusEnum.执行中.getValue());
        jobStatus.add(JobStatusEnum.队列中.getValue());
        queryWrapper.in(TJob::getJobStatus, jobStatus);
        Long count = tJobService.count(queryWrapper);
        if (count < 1 && tJobService.save(tJob)) {
            return result.success("添加成功");
        } else {
            return result.error("该任务已存在,添加失败！");
        }
    }


    /**
     * 编辑任务信息
     */
    @PutMapping("/edit")
    @ApiOperation(value = "编辑任务信息", notes = "作者：pinai")
    public Result<TJob> edit(@RequestBody @Validated(Update.class) TJob tJob) {
        Result<TJob> result = new Result<>();
        if (tJobService.updateById(tJob)) {
            return result.success("更新成功");
        } else {
            return result.error("更新失败");
        }
    }


    /**
     * 更新任务状态
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新任务状态", notes = "作者：pinai")
    public Result<TJob> update(@RequestBody @Validated(Update.class) List<TJobVo> tJobVoList) {
        List<TJob> allJob = tJobService.list();
        Map<String, Long> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(allJob)) {
            map = allJob.stream().collect(Collectors.toMap(TJob::getJobId, TJob::getId, (entity1, entity2) -> entity1));
        }
        Result<TJob> result = new Result<>();
        List<TJob> list = beanConvertHelper.convertList(tJobVoList, TJob.class);
        for (TJob job : list) {
            if (map.containsKey(job.getJobId())) {
                job.setId(map.get(job.getJobId()));
                tJobService.updateById(job);
            }
        }
        return result.success("更新成功");
    }

    /**
     * 删除用户接口
     */
    @DeleteMapping("/deleteById")
    @ApiOperation(value = "根据ID删除任务信息,批量删除以',' 分割", notes = "作者：pinai")
    @ApiImplicitParam(paramType = "query", name = "ids", value = "对象id", required = true, dataType = "String")
    public Result<TJob> delete(String ids) {
        Result<TJob> result = new Result<>();
        Long[] userIds = ConvertUtil.toLongArray(ids);
        if (tJobService.removeByIds(Arrays.asList(userIds))) {
            return result.success("删除成功");
        } else {
            return result.error("删除失败");
        }
    }

    /**
     * 根据任务信息Id查询任务信息信息
     * query --> 请求参数的获取：@RequestParam
     * path（用于restful接口）--> 请求参数的获取：@PathVariable
     */
    @GetMapping("/getById/{id}")
    @ApiImplicitParam(paramType = "path", name = "id", value = "任务信息id", required = true, dataType = "Long")
    @ApiOperation(value = "根据ID查询任务信息", notes = "作者：pinai")
    public Result<TJob> getUserById(@PathVariable("id") long id) {
        Result<TJob> result = new Result<>();
        TJob tJob = tJobService.getById(id);
        if (null != tJob) {
            result.success("获取数据成功", tJob);
        } else {
            result.error("查询的对象不存在");
        }
        return result;
    }

    /**
     * 查询任务信息列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询任务信息列表", notes = "作者：pinai")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", required = true, dataType = "int", paramType = "query")
    })
    public Result<PaginateData> list(@RequestBody TJob tJob, @RequestParam(value = "pageNum", defaultValue = "1") int pageNum, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TJob> list = tJobService.selectTJobList(tJob);
        Result<PaginateData> result = new Result<>();
        result.setResult(getDataTable(list));
        return result;
    }
}
