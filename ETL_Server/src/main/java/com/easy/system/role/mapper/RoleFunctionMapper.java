package com.easy.system.role.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.role.dto.RoleFunctionDTO;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.role.vo.RoleFunctionVo;

/**
 * 角色功能关联表-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface RoleFunctionMapper extends MapperDao<RoleFunction> {
	@Delete("DELETE FROM TR_ROLE_FUNCTION  WHERE R_ID IN("
			+ "SELECT D.R_ID FROM TD_ROLE D WHERE D.COMPANY_ID=#{companyId})"
			+ " AND F_ID NOT IN(SELECT D.F_ID FROM TD_COMPANY_FUNCTION D WHERE D.COMPANY_ID=#{companyId})")
	void deleteByCompanyId(String companyId);

	List<RoleFunctionVo> queryRoleFunctionAll(@Param("param") RoleFunctionDTO param);

}

