package com.easy.system.dict.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.dict.dto.DictDTO;
import com.easy.system.dict.entity.Dict;
import com.easy.system.dict.vo.DictVo;

/**
 * 字典主表-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface DictMapper extends MapperDao<Dict> {

	@DataPermission(tableName = "TD_DICT", tableAlias = "D")
	List<DictVo> queryDictPage(IPage<DictVo> page, @Param("param") DictDTO param);

	@DataPermission(tableName = "TD_DICT", tableAlias = "D")
	List<DictVo> queryDictAll(@Param("param") DictDTO param);

	@DataPermission(tableName = "TD_DICT", tableAlias = "D")
	DictVo queryDictByCondition(@Param("param") DictDTO param);
	
}

