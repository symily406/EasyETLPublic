package com.easy.etl.dbSource.service.impl;

import java.util.List;

import com.easy.etl.dbSource.dto.DbSourceTableDTO;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.easy.etl.dbSource.mapper.DbSourceTableMapper;
import com.easy.etl.dbSource.service.IDbSourceTableService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;

/**
 * 数据源表-服务类
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Service
public class DbSourceTableServiceImpl implements IDbSourceTableService {

    @Resource
    private DbSourceTableMapper dbSourceTableMapper;

    @Override
    public boolean saveOrUpdateDbSourceTable(DbSourceTable dbSourceTable) {
        return dbSourceTableMapper.insertOrUpdate(dbSourceTable);
    }

    @Override
    public List<DbSourceTable> queryDbSourceTables(DbSourceTableDTO param) {
        return dbSourceTableMapper.queryDbSourceTables(param);
    }

    @Override
    public DbSourceTable queryDbSourceTableById(String tableId) {
        return dbSourceTableMapper.selectById(tableId);
    }

}

