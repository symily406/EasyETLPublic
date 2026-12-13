package com.easy.system.indexPage.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.indexPage.dto.IndexPageDTO;
import com.easy.system.indexPage.entity.IndexPage;
import com.easy.system.indexPage.vo.IndexPageVo;

/**
 * 系统首页-接口
 * @author 
 * @time 
 */
@Mapper
public interface IndexPageMapper extends MapperDao<IndexPage> {
	
	@DataPermission(tableName = "TD_SYSTEM_INDEX_PAGE", tableAlias = "D")
	List<IndexPageVo> queryindexPagePage(IPage<IndexPageVo> page,@Param("param")IndexPageDTO  param);

	@DataPermission(tableName = "TD_SYSTEM_INDEX_PAGE", tableAlias = "D")
	List<IndexPageVo> queryindexPageAll(@Param("param")IndexPageDTO  param);

	@DataPermission(tableName = "TD_SYSTEM_INDEX_PAGE", tableAlias = "D")
	IndexPageVo queryindexPageByCondition(@Param("param")IndexPageDTO  param);
	
}

