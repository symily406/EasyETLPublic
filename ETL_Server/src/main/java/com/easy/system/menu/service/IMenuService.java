package com.easy.system.menu.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.core.dto.UserInfoDTO;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.menu.dto.MenuDTO;
import com.easy.system.menu.dto.MenuRoleDTO;
import com.easy.system.menu.entity.Menu;
import com.easy.system.menu.vo.StaffMenuVo;
import com.easy.system.menu.vo.MenuCompanyVo;
import com.easy.system.menu.vo.MenuTreeVo;
import com.easy.system.menu.vo.MenuVo;

/**
 * 系统菜单-服务类
 *
 * @author
 * @time
 */
public interface IMenuService extends IBaseService<Menu> {

	public List<MenuCompanyVo> menuRoleTree(MenuDTO menu,MenuRoleDTO menuRole);

	public List<MenuCompanyVo> menuCompanyTree(MenuDTO menu,MenuRoleDTO menuRole);

	public List<StaffMenuVo> staffMenuTree(MenuDTO menu);

	public boolean removeBatchByIds(String menuIds);

	public List<MenuTreeVo> menuTree(MenuDTO param);

	public boolean saveOrUpdateMenu(Menu menu, UserInfoDTO userInfoDTO);

	public boolean updateMenuEnable(Menu menu);

	IPage<StaffMenuVo> queryMenuPage(IPage<StaffMenuVo> page, MenuDTO param);

	List<MenuVo> queryMenuAll(MenuDTO param);

	public StaffMenuVo queryMenuByCondition(MenuDTO param);
	
}

