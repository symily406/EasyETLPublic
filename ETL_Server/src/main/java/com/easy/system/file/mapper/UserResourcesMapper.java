package com.easy.system.file.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.file.dto.UserResourcesDTO;
import com.easy.system.file.entity.UserResources;
import com.easy.system.file.vo.UserResourcesVo;

/**
 * 用户资源-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface UserResourcesMapper extends MapperDao<UserResources> {

	@DataPermission(tableName = "TF_USER_RESOURCES", tableAlias = "D")
	List<UserResourcesVo> queryUserResourcesPage(IPage<UserResourcesVo> page, @Param("param") UserResourcesDTO param);

	@DataPermission(tableName = "TF_USER_RESOURCES", tableAlias = "D")
	List<UserResourcesVo> queryUserResourcesAll(@Param("param") UserResourcesDTO param);

	@DataPermission(tableName = "TF_USER_RESOURCES", tableAlias = "D")
	UserResourcesVo queryUserResourcesByCondition(@Param("param") UserResourcesDTO param);
	
}

