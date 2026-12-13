package com.easy.system.role.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.role.dto.RoleDTO;
import com.easy.system.role.entity.Role;
import com.easy.system.role.vo.RoleVo;

/**
 * 角色-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface RoleMapper extends MapperDao<Role> {
	public 	List<Role> queryRolesByStaffId(String staffId);
	
	List<RoleVo> queryStaffRole(String staffId);

	List<RoleVo> queryRolePage(IPage<RoleVo> page, @Param("param") RoleDTO param);

	List<RoleVo> queryRoleAll(@Param("param") RoleDTO param);

	RoleVo queryRoleByCondition(@Param("param") RoleDTO param);
	
}

