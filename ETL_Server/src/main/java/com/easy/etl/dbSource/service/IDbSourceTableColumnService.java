package com.easy.etl.dbSource.service;

import java.util.List;

import com.easy.etl.dbSource.dto.DbSourceTableColumnDTO;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 数据源表字段-服务类
 *
 * @author 邵勇
 * @time 2025-10-08
 */
public interface IDbSourceTableColumnService {

    public boolean saveOrUpdateDbSourceTableColumn(DbSourceTableColumn dbSourceTableColumn);

    List<DbSourceTableColumn> queryDbSourceTableColumn(DbSourceTableColumnDTO param);

    DbSourceTableColumn getDbSourceTableColumnByTableId(String id);

}

