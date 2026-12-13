package com.easy.etl.dbSource.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.dbSource.dto.DbSourceDTO;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

import java.util.List;

/**
 * 数据源-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IDbSourceService extends IBaseService<DbSource> {

	public boolean saveOrUpdateDbSource(DbSource dbSource, DbSourceOpsAction dbSourceOpsAction);

	IPage<DbSourceVo> queryDbSourcePage(IPage<DbSourceVo> page, DbSourceDTO param);

	List<DbSourceVo> queryDbSourceAll(DbSourceDTO param);

	public DbSourceVo queryDbSourceByCondition(DbSourceDTO param);

	public DbSourceVo getDbSourceById(String dbSourceId);

	public void  deleteDbSourceById(String dbSourceId);
}

