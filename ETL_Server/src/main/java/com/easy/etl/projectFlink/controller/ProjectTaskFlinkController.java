package com.easy.etl.projectFlink.controller;

import jakarta.validation.constraints.NotNull;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import com.easy.etl.projectTask.entity.ProjectTaskFlinkSavepointPath;
import com.easy.etl.projectTask.service.IProjectTaskFlinkSavepointPathService;
import com.easy.etl.projectTask.service.IProjectTaskFlinkService;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.hadoop.thirdparty.protobuf.Api;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.page.Condition;
import com.spring.boot.ext.plugin.mybatis.page.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  FLINK任务-控制器
 *  @author 邵勇
 *  @time 2025-10-08
 *
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/projectTaskFlink")
public class ProjectTaskFlinkController extends BaseController {

	@Autowired
	private IProjectTaskFlinkService projectTaskFlinkService;

	@Autowired
	private IProjectTaskFlinkSavepointPathService projectTaskFlinkSavepointPathService;

	@SaCheckLogin
	@DebugAnnotation(desc = "Flink项目任务-根据主键返回")
	@GetMapping(value = "/getById")
	public ApiResult<ProjectTaskFlink> getById(@NotNull(message = "主键不能为空") String taskId) {
		return ApiResult.ok(projectTaskFlinkService.getById(taskId));
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "Flink项目任务savepoint-根据主键返回")
	@GetMapping(value = "/getSavepointById")
	public ApiResult getSavepointById(@NotNull(message = "主键不能为空") String taskId) {
		List<ProjectTaskFlinkSavepointPath> list=projectTaskFlinkSavepointPathService.list(
				new LambdaQueryWrapper<ProjectTaskFlinkSavepointPath>()
						.eq(ProjectTaskFlinkSavepointPath::getTaskId,taskId)
						.eq(ProjectTaskFlinkSavepointPath::getIsDel,1)
						.orderByDesc(ProjectTaskFlinkSavepointPath::getAddTime)
		);
		return ApiResult.ok(list);
	}
}

