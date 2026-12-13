package com.easy.etl.dbSource.dto;

import com.easy.etl.dbSource.entity.DbSourceTable;

import java.util.List;

/**
 * 数据源表-数据传输对象实体类
 *
 * @author 邵勇
 * @time 2025-10-08
 */
public class DbSourceTableDTO extends DbSourceTable {
    private List<String> dbSourceIds;

    public List<String> getDbSourceIds() {
        return dbSourceIds;
    }

    public void setDbSourceIds(List<String> dbSourceIds) {
        this.dbSourceIds = dbSourceIds;
    }
}

