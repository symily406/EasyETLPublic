package com.easy.system.menu.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.menu.dto.MenuRoleDTO;
import com.easy.system.menu.entity.MenuRole;
import com.easy.system.menu.vo.MenuRoleVo;
import com.easy.etl.core.dto.UserInfoDTO;

/**
 * 菜单权限-服务类
 * @author 
 * @time 
 */
public interface  IMenuRoleService extends IBaseService<MenuRole> {
	
	public boolean beatchRemoveMenuRole(String roleIds);
	
	public boolean saveOrUpdateMenuRoleBatch(List<MenuRole> roles,UserInfoDTO userInfoDTO);
	
	public boolean saveOrUpdateMenuRole(MenuRole menuRole,UserInfoDTO userInfoDTO);

	IPage<MenuRoleVo> queryMenuRolePage(IPage<MenuRoleVo> page,MenuRoleDTO param);

	List<MenuRoleVo> queryMenuRoleAll(MenuRoleDTO param);

	public MenuRoleVo queryMenuRoleByCondition(MenuRoleDTO param);
	
}

