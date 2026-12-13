package com.easy.system.role.service;

import java.util.List;

import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.role.dto.RoleFunctionDTO;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.role.vo.RoleFunctionVo;

/**
 * 角色功能关联表-服务类
 * @author 
 * @time 
 */
public interface  IRoleFunctionService extends IBaseService<RoleFunction> {

	public boolean saveOrUpdateRoleFunction(RoleFunction roleFunction);

	List<RoleFunctionVo> queryRoleFunctionAll(RoleFunctionDTO param);

}

