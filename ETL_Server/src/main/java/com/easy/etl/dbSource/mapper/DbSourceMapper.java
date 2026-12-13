package com.easy.etl.dbSource.mapper;

import java.util.List;

import com.easy.etl.dbSource.dto.DbSourceDTO;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.dbSourceType.entity.DbSourceType;
import com.github.yulichang.query.MPJLambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 数据源-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface DbSourceMapper extends MapperDao<DbSource> {

	List<DbSourceVo> queryDbSourcePage(IPage<DbSourceVo> page, @Param("param") DbSourceDTO param);

	List<DbSourceVo> queryDbSourceAll(@Param("param")DbSourceDTO  param);

	DbSourceVo queryDbSourceByCondition(@Param("param")DbSourceDTO  param);
	
	default DbSourceVo getDbSourceById(String dbSourceId) {
		MPJLambdaWrapper wrapper = new MPJLambdaWrapper<DbSource>()
				.selectAll(DbSource.class)
				.select(DbSourceType::getSourceTypeCode)
				.leftJoin(DbSourceType.class, DbSourceType::getSourceTypeId, DbSource::getSourceTypeId)
				.eq(DbSource::getDbSourceId, dbSourceId);
		return selectJoinOne(DbSourceVo.class, wrapper);
	}
}

