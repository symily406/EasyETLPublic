package com.easy.etl.dbSource.service;

import java.util.List;

import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 数据源运维动作配置表-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
public interface  IDbSourceOpsActionService {
    
    public boolean saveOrUpdateDbSourceOpsAction(DbSourceOpsAction dbSourceOpsAction);

    public DbSourceOpsAction getDbSourceOpsActionById(String opsActionId);

    public void addDbSourceOpsActionToTaskJob();
}

