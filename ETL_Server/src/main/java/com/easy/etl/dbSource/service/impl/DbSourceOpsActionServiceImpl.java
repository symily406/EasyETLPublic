package com.easy.etl.dbSource.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.easy.etl.datax.model.s3a.PostAction;
import com.easy.etl.dbSource.dto.DbSourceDTO;
import com.easy.etl.dbSource.dto.DbSourceTableDTO;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.easy.etl.dbSource.mapper.DbSourceMapper;
import com.easy.etl.dbSource.mapper.DbSourceOpsActionMapper;
import com.easy.etl.dbSource.mapper.DbSourceTableMapper;
import com.easy.etl.dbSource.service.IDbSourceOpsActionService;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.em.*;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.mapper.RunTaskJobMapper;
import com.easy.etl.utils.CronCalculator;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.mybatis.IdGenerator.IdBulider;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据源运维动作配置表-服务类
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Service
public class DbSourceOpsActionServiceImpl implements IDbSourceOpsActionService {

    @Autowired
    private DbSourceOpsActionMapper dbSourceOpsActionMapper;
    @Autowired
    private RunTaskJobMapper runTaskJobMapper;

    @Autowired
    private DbSourceMapper dbSourceMapper;

    @Autowired
    private DbSourceTableMapper dbSourceTableMapper;

    @Override
    public boolean saveOrUpdateDbSourceOpsAction(DbSourceOpsAction dbSourceOpsAction) {
        return dbSourceOpsActionMapper.insertOrUpdate(dbSourceOpsAction);
    }

    @Override
    public DbSourceOpsAction getDbSourceOpsActionById(String opsActionId) {
        return dbSourceOpsActionMapper.selectById(opsActionId);
    }

    @Override
    public void addDbSourceOpsActionToTaskJob() {
        
        List<DbSourceOpsAction> metadatas = dbSourceOpsActionMapper.queryAll(
                new LambdaQueryWrapper<DbSourceOpsAction>().eq(DbSourceOpsAction::getMetadataEnabled, 1)
                        .le(DbSourceOpsAction::getMetadataNextExecuteTime, new Date())
        );

        List<DbSourceOpsAction> maintenances = dbSourceOpsActionMapper.queryAll(
                new LambdaQueryWrapper<DbSourceOpsAction>().eq(DbSourceOpsAction::getMaintenanceEnabled, 1)
                        .le(DbSourceOpsAction::getMaintenanceNextExecuteTime, new Date())
        );
        if (!ObjectUtils.isEmpty(metadatas) || !ObjectUtils.isEmpty(maintenances)) {
            DbSourceDTO dbSourceDTO = new DbSourceDTO();
            List<DbSourceVo> dbSourceVos = dbSourceMapper.queryDbSourceAll(dbSourceDTO);
            Map<String, String> dbMap = dbSourceVos.stream().collect(HashMap::new, (k, v) -> k.put(v.getDbSourceId(), v.getSourceTypeName()), HashMap::putAll);
            if (!ObjectUtils.isEmpty(metadatas)) {
                for (DbSourceOpsAction dbSourceOpsAction : metadatas) {
                    DbSourceVo dbSourceVo = dbSourceVos.stream().filter(db -> db.getDbSourceId().equals(dbSourceOpsAction.getDbSourceId())).findFirst().orElse(null);
                    TaskJobInfo taskJobInfo=new TaskJobInfo();
                    BeanUtils.copyProperties(dbSourceVo, taskJobInfo);
                    taskJobInfo.setMetadataType(MetadataTypeEnum.BATCH.getType());
                    taskJobInfo.setWorkSpaceType(String.valueOf(WorkSpaceTypeEnum.DB_METADATA.getType()));
                    addTaskJob(dbSourceOpsAction, dbMap, WorkSpaceTypeEnum.DB_METADATA, JsonKit.toJsonString(taskJobInfo));
                }
            }
            if (!ObjectUtils.isEmpty(maintenances)) {
                DbSourceTableDTO param=new DbSourceTableDTO();
                param.setDbSourceIds(maintenances.stream().map(DbSourceOpsAction::getDbSourceId).collect(Collectors.toList()));
                List<DbSourceTable> dbSourceTables=dbSourceTableMapper.queryDbSourceTables(param);

                for (DbSourceOpsAction dbSourceOpsAction : maintenances) {
                    List<DbSourceTable> tables=dbSourceTables.stream().filter(v->v.getDbSourceId().equals(dbSourceOpsAction.getDbSourceId())).collect(Collectors.toList());
                    if (ObjectUtils.isEmpty(tables)){
                        continue;
                    }
                    DbSourceVo dbSourceVo = dbSourceVos.stream().filter(db -> db.getDbSourceId().equals(dbSourceOpsAction.getDbSourceId())).findFirst().orElse(null);
                    TaskJobInfo taskJobInfo=new TaskJobInfo();
                    BeanUtils.copyProperties(dbSourceVo, taskJobInfo);

                    List<PostAction> postActions = new ArrayList<>();
                    if (dbSourceOpsAction.getRewriteDataFilesEnabled() == 1) {
                        postActions.add(PostAction.rewriteDataFiles());
                    }

                    if (dbSourceOpsAction.getExpireSnapshotsEnabled() == 1) {
                        switch (IcebergFrequencyEnum.getEnumByCode(dbSourceOpsAction.getExpireSnapshotsMethod())) {
                            case DAILY ->
                                    postActions.add(PostAction.expireSnapshotsDay(dbSourceOpsAction.getExpireSnapshotsClearTime(), dbSourceOpsAction.getExpireSnapshotsRetainLast()));
                            case HOURLY ->
                                    postActions.add(PostAction.expireSnapshotsHour(dbSourceOpsAction.getExpireSnapshotsClearTime(), dbSourceOpsAction.getExpireSnapshotsRetainLast()));
                        }
                        postActions.add(PostAction.removeOrphanFiles(24));
                    }

                    if (dbSourceOpsAction.getRewriteManifestsEnabled() == 1) {
                        postActions.add(PostAction.rewriteManifests());
                    }
                    taskJobInfo.setPostActions(postActions);

                    for (DbSourceTable dbSourceTable : tables) {
                        String tableName = "";
                        if (StringUtils.isNotBlank(dbSourceVo.getDbSchema())) {
                            tableName += dbSourceVo.getDbSchema() + ".";
                        }
                        if (StringUtils.isNotBlank(dbSourceVo.getDbCatalog())) {
                            tableName += dbSourceVo.getDbCatalog() + ".";
                        }
                        if (StringUtils.isNotBlank(dbSourceTable.getTableName())) {
                            tableName += dbSourceTable.getTableName();
                        }
                        taskJobInfo.setTableName(tableName);
                        taskJobInfo.setWorkSpaceType(String.valueOf(WorkSpaceTypeEnum.ICEBERG_MAINTENANC.getType()));
                        addTaskJob(dbSourceOpsAction, dbMap, WorkSpaceTypeEnum.ICEBERG_MAINTENANC, JsonKit.toJsonString(taskJobInfo));
                    }
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void addTaskJob(DbSourceOpsAction dbSourceOpsAction, Map<String, String> dbMap, WorkSpaceTypeEnum workSpaceTypeEnum, String scriptContent) {
        RunTaskJob runTaskJob = new RunTaskJob();
        runTaskJob.setJobId(IdBulider.id());
        runTaskJob.setTaskId(dbSourceOpsAction.getDbSourceId());
        runTaskJob.setTaskType(TaskTypeEnum.ROUTINE_TASK.getType());
        runTaskJob.setStatus(TaskStatusEnum.TO_BE_ALLOCATED.getStatus());
        runTaskJob.setScriptContent(scriptContent);
        runTaskJob.setWorkSpaceType(workSpaceTypeEnum.getType());
        runTaskJob.setTaskFolderId("0");
        runTaskJob.setProjectId(dbSourceOpsAction.getDbSourceId());
        runTaskJob.setDbSourceId(dbSourceOpsAction.getDbSourceId());
        runTaskJob.setNextRunTime(new Date());
        runTaskJob.setProjectWorkSpaceLayerRelId("0");
        runTaskJob.setProjectWorkSpaceId("0");
        runTaskJob.setAddType(TaskAddTypeEnum.ADD_TYPE_0.getType());
        runTaskJob.setIsRetry(0);
        runTaskJob.setRunNum(0);
        runTaskJob.setDbType(dbMap.get(dbSourceOpsAction.getDbSourceId()));
        runTaskJob.setPreScriptContent(null);
        runTaskJob.setCompanyId(dbSourceOpsAction.getCompanyId());
        runTaskJob.setOrgId(dbSourceOpsAction.getOrgId());
        runTaskJobMapper.insert(runTaskJob);
        switch (workSpaceTypeEnum) {
            case DB_METADATA:
                dbSourceOpsActionMapper.update(
                        new LambdaUpdateWrapper<DbSourceOpsAction>()
                                .eq(DbSourceOpsAction::getOpsActionId, dbSourceOpsAction.getOpsActionId())
                                .set(DbSourceOpsAction::getMetadataNextExecuteTime, DateUtil.toLocalDateTime(CronCalculator.calculator(dbSourceOpsAction.getMetadataCron())))
                );
                break;
            case ICEBERG_MAINTENANC:
                dbSourceOpsActionMapper.update(
                        new LambdaUpdateWrapper<DbSourceOpsAction>()
                                .eq(DbSourceOpsAction::getOpsActionId, dbSourceOpsAction.getOpsActionId())
                                .set(DbSourceOpsAction::getMaintenanceNextExecuteTime, DateUtil.toLocalDateTime(CronCalculator.calculator(dbSourceOpsAction.getMaintenanceCron())))
                );
                break;
        }
    }

}

