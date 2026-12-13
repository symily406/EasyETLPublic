package com.easy.etl.kill.mapper;


import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.em.TaskStatusEnum;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.kill.entity.KillJob;
import com.easy.etl.kill.vo.KillJobVO;
import com.github.yulichang.query.MPJLambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Arrays;
import java.util.List;

/**
 * 执行器杀死任务表-接口
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface KillJobMapper extends MapperDao<KillJob> {

    default List<KillJobVO> queryKillJobAll(@Param("ip") String ip) {
        MPJLambdaWrapper wrapper = new MPJLambdaWrapper<KillJob>()
                .selectAll(KillJob.class)
                .select(ExecuteJob::getNomadAddress
                        ,ExecuteJob::getIsAuthEnabled
                        ,ExecuteJob::getToken
                        ,ExecuteJob::getNamespace
                        ,ExecuteJob::getJdbcUrl
                        ,ExecuteJob::getJobmanagerRest
                        ,ExecuteJob::getExecutionMethod
                        ,ExecuteJob::getTaskType
                )
                .leftJoin(ExecuteJob.class, ExecuteJob::getJobId, KillJob::getJobId)
                .in(KillJob::getStatus, Arrays.asList(TaskStatusEnum.WATE_TASK_STOP.getStatus()))
                .eq(StringUtils.isNotBlank(ip), KillJob::getIp, ip);
        return selectJoinList(KillJobVO.class, wrapper);
    }

}
