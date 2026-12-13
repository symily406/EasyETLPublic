package com.easy.etl.projectTaskEvn.service.impl;

import java.util.Arrays;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easy.etl.common.exception.util.ServiceExceptionUtil;
import com.easy.etl.conf.service.IConfService;
import com.easy.etl.conf.utils.ConfConvert;
import com.easy.etl.conf.vo.ConfVo;
import com.easy.etl.em.TaskSchedulerEnum;
import com.easy.etl.projectTask.entity.ProjectTask;
import com.easy.etl.projectTask.mapper.ProjectTaskMapper;
import com.easy.etl.projectTaskEvn.entity.ProjectTaskEvn;
import com.easy.etl.projectTaskEvn.mapper.ProjectTaskEvnMapper;
import com.easy.etl.projectTaskEvn.service.IProjectTaskEvnService;
import com.spring.boot.ext.api.ApiResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

/**
 * 任务环境变量-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Service
public class ProjectTaskEvnServiceImpl extends BaseServiceImpl<ProjectTaskEvnMapper, ProjectTaskEvn> implements IProjectTaskEvnService {
    @Autowired
    private ProjectTaskMapper projectTaskMapper;

    @Autowired
    private IConfService confService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdateProjectTaskEvn(ProjectTaskEvn projectTaskEvn, int taskStep) {
        
        ProjectTask task = new ProjectTask();
        task.setTaskStep(taskStep);
        task.setTaskId(projectTaskEvn.getTaskId());
        projectTaskMapper.updateById(task);
        return saveOrUpdate(projectTaskEvn);
    }

    @Override
    public List<ProjectTaskEvn> getProjectTaskEvns(String taskId) {
        ConfVo confVo = confService.getConf();
        if (ObjectUtils.isEmpty(confVo)) {
            throw ServiceExceptionUtil.exception("请先对系统进行配置");
        }
        ProjectTask projectTask = projectTaskMapper.selectById(taskId);
        if (ObjectUtils.isEmpty(projectTask)) {
            throw ServiceExceptionUtil.exception("任务不存在");
        }
        List<ProjectTaskEvn> projectTaskEvns = baseMapper.selectList(
                new LambdaQueryWrapper<ProjectTaskEvn>()
                        .eq(ProjectTaskEvn::getTaskId, taskId)
        );
        ProjectTaskEvn projectTaskEvnYarn = projectTaskEvns.stream().filter(v -> TaskSchedulerEnum.getTaskSchedulerEnum(v.getTaskSchedulerType()) == TaskSchedulerEnum.YARN).findFirst().orElse(null);
        ProjectTaskEvn projectTaskEvnNomad = projectTaskEvns.stream().filter(v -> TaskSchedulerEnum.getTaskSchedulerEnum(v.getTaskSchedulerType()) == TaskSchedulerEnum.NOMAD).findFirst().orElse(null);
        if (ObjectUtils.isEmpty(projectTaskEvnYarn)) {
            projectTaskEvnYarn = new ProjectTaskEvn();
            projectTaskEvnYarn.setEvnContent(ConfConvert.convertToStr(confVo, projectTask.getWorkSpaceType(), TaskSchedulerEnum.YARN));
            projectTaskEvnYarn.setTaskSchedulerType(TaskSchedulerEnum.YARN.getType());
        }
        if (StringUtils.isBlank(projectTaskEvnYarn.getEvnContent())) {
            projectTaskEvnYarn.setEvnContent(ConfConvert.convertToStr(confVo, projectTask.getWorkSpaceType(), TaskSchedulerEnum.YARN));
            projectTaskEvnYarn.setTaskSchedulerType(TaskSchedulerEnum.YARN.getType());
        }
        if (ObjectUtils.isEmpty(projectTaskEvnNomad)) {
            projectTaskEvnNomad = new ProjectTaskEvn();
            projectTaskEvnNomad.setEvnContent(ConfConvert.convertToStr(confVo, projectTask.getWorkSpaceType(), TaskSchedulerEnum.NOMAD));
            projectTaskEvnNomad.setTaskSchedulerType(TaskSchedulerEnum.NOMAD.getType());
        }
        if (StringUtils.isBlank(projectTaskEvnNomad.getEvnContent())) {
            projectTaskEvnNomad.setEvnContent(ConfConvert.convertToStr(confVo, projectTask.getWorkSpaceType(), TaskSchedulerEnum.YARN));
            projectTaskEvnNomad.setTaskSchedulerType(TaskSchedulerEnum.YARN.getType());
        }
        return Arrays.asList(projectTaskEvnYarn, projectTaskEvnNomad);
    }

    @Override
    public ProjectTaskEvn getCurrentProjectTaskEvn(String taskId) {
        ConfVo confVo = confService.getConf();
        if (ObjectUtils.isEmpty(confVo)) {
            throw ServiceExceptionUtil.exception("请先对系统进行配置");
        }
        ProjectTaskEvn projectTaskEvn = null;
        List<ProjectTaskEvn> projectTaskEvns = getProjectTaskEvns(taskId);
        switch (TaskSchedulerEnum.getTaskSchedulerEnum(confVo.getConfBase().getTaskSchedulerType())) {
            case YARN:
                projectTaskEvn= projectTaskEvns.stream().filter(v -> TaskSchedulerEnum.getTaskSchedulerEnum(v.getTaskSchedulerType()) == TaskSchedulerEnum.YARN).findFirst().orElse(null);
                break;
            case NOMAD:
                projectTaskEvn= projectTaskEvns.stream().filter(v -> TaskSchedulerEnum.getTaskSchedulerEnum(v.getTaskSchedulerType()) == TaskSchedulerEnum.NOMAD).findFirst().orElse(null);
                break;
        }
        return projectTaskEvn;
    }
}

