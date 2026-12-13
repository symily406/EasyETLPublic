package com.easy.etl.dbSource.service.impl;
import java.util.List;

import com.easy.etl.dbSource.dto.DbSourceTableColumnDTO;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import com.easy.etl.dbSource.mapper.DbSourceTableColumnMapper;
import com.easy.etl.dbSource.service.IDbSourceTableColumnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;

/**
 * 数据源表字段-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
@Service
public class DbSourceTableColumnServiceImpl  implements IDbSourceTableColumnService {

	@Autowired
	private DbSourceTableColumnMapper dbSourceTableColumnMapper;
	
	@Override
	public boolean saveOrUpdateDbSourceTableColumn(DbSourceTableColumn dbSourceTableColumn) {
		return dbSourceTableColumnMapper.insertOrUpdate(dbSourceTableColumn);
	}

	@Override
	public List<DbSourceTableColumn> queryDbSourceTableColumn(DbSourceTableColumnDTO param) {
		return dbSourceTableColumnMapper.queryDbSourceTableColumn(param);
	}

	@Override
	public DbSourceTableColumn getDbSourceTableColumnByTableId(String id) {
		return dbSourceTableColumnMapper.selectById(id);
	}
}

