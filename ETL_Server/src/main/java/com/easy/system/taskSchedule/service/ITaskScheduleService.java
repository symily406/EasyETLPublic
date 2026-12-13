package com.easy.system.taskSchedule.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.system.dict.entity.Dict;
import com.easy.system.taskSchedule.dto.TaskScheduleDTO;
import com.easy.system.taskSchedule.entity.TaskSchedule;
import com.easy.system.taskSchedule.vo.TaskScheduleVo;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 任务调度-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  ITaskScheduleService extends IBaseService<TaskSchedule> {

	public boolean manuallyOnceTaskSchedule(TaskSchedule taskSchedule);

	public boolean startTaskSchedule(TaskSchedule taskSchedule);

	public boolean stopTaskSchedule(String taskScheduleId);

	public boolean addTaskSchedule(TaskSchedule taskSchedule);

	public boolean cancelTaskSchedule(String taskScheduleId);

	public boolean stopedTaskSchedule(String taskScheduleId);

	public boolean beginTaskSchedule(String taskScheduleId);

	public boolean saveOrUpdateTaskSchedule(TaskSchedule taskSchedule);

	IPage<TaskScheduleVo> queryTaskSchedulePage(IPage<TaskScheduleVo> page, TaskScheduleDTO param);

	List<TaskScheduleVo> queryTaskScheduleAll(TaskScheduleDTO param);

	boolean bootUpTaskSchedule();

	void systemTaskScheduleStart();
}

