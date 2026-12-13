package com.easy.system.role.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.role.dto.RoleDTO;
import com.easy.system.role.entity.Role;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.role.vo.RoleTreeVo;
import com.easy.system.role.vo.RoleVo;

/**
 * 角色-服务类
 * 
 * @author
 * @time
 */
public interface IRoleService extends IBaseService<Role> {

	public 	List<Role> queryRolesByStaffId(String staffId);
	
	public boolean saveOrUpdateRole(Role role, List<RoleFunction> roleFunctions,String dataScopeStaff,String dataScopeOrgId);

	IPage<RoleVo> queryRolePage(IPage<RoleVo> page, RoleDTO param);

	List<RoleVo> queryOrgRoles(RoleDTO param);

	List<RoleTreeVo> queryRoleTree(CompanyDTO companyDTO, OrgDTO orgDTO, RoleDTO roleDTO);

	public RoleVo queryRoleByCondition(RoleDTO param);
	
	public boolean deleteRoleById(String roleId);
}

