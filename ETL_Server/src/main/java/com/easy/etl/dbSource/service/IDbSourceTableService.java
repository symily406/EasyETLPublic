package com.easy.etl.dbSource.service;

import java.util.List;

import com.easy.etl.dbSource.dto.DbSourceTableDTO;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 数据源表-服务类
 *
 * @author 邵勇
 * @time 2025-10-08
 */
public interface IDbSourceTableService {

    public boolean saveOrUpdateDbSourceTable(DbSourceTable dbSourceTable);

    public List<DbSourceTable> queryDbSourceTables(DbSourceTableDTO dbSourceTableDTO);

    public DbSourceTable queryDbSourceTableById(String tableId);
}

