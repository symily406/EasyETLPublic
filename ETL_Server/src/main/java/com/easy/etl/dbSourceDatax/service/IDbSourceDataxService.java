package com.easy.etl.dbSourceDatax.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.dbSourceDatax.dto.DbSourceDataxDTO;
import com.easy.etl.dbSourceDatax.entity.DbSourceDatax;
import com.easy.etl.dbSourceDatax.vo.DbSourceDataxVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 数据源datax模板-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IDbSourceDataxService extends IBaseService<DbSourceDatax> {

	public boolean saveOrUpdateDbSourceDatax(DbSourceDatax dbSourceDatax);

	IPage<DbSourceDataxVo> queryDbSourceDataxPage(IPage<DbSourceDataxVo> page, DbSourceDataxDTO param);

	List<DbSourceDataxVo> queryDbSourceDataxAll(DbSourceDataxDTO param);

	public DbSourceDataxVo queryDbSourceDataxByCondition(DbSourceDataxDTO param);
	
}

