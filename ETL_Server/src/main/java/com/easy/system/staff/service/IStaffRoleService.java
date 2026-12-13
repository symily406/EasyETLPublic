package com.easy.system.staff.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.staff.dto.StaffRoleDTO;
import com.easy.system.staff.entity.StaffRole;
import com.easy.system.staff.vo.StaffRoleVo;

/**
 * 角色用户关联-服务类
 * @author 
 * @time 
 */
public interface  IStaffRoleService extends IBaseService<StaffRole> {

	public boolean saveOrUpdateStaffRole(StaffRole staffRole);

	IPage<StaffRoleVo> queryStaffRolePage(IPage<StaffRoleVo> page,StaffRoleDTO param);

	List<StaffRoleVo> queryStaffRoleAll(StaffRoleDTO param);

	public StaffRoleVo queryStaffRoleByCondition(StaffRoleDTO param);
	
}

