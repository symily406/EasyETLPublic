package com.easy.etl.runTaskJob.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.datax.report.RunnerReport;
import com.easy.etl.runTaskJob.dto.RunTaskJobLogDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJobLog;
import com.easy.etl.runTaskJob.model.LogInfo;
import com.easy.etl.runTaskJob.vo.RunTaskJobLogVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 任务运行日志-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IRunTaskJobLogService extends IBaseService<RunTaskJobLog> {

    public boolean saveOrUpdateRunTaskJobLogSync(RunnerReport report);

    public boolean saveOrUpdateRunTaskJobLog(LogInfo logInfo, Integer cacheResult);

    IPage<RunTaskJobLogVo> queryRunTaskJobLogPage(IPage<RunTaskJobLogVo> page, RunTaskJobLogDTO param);

    List<RunTaskJobLogVo> queryRunTaskJobLogAll(RunTaskJobLogDTO param);

    public RunTaskJobLogVo queryRunTaskJobLogByCondition(RunTaskJobLogDTO param);
    
}

