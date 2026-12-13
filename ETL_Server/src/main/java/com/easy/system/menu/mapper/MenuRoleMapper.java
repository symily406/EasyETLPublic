package com.easy.system.menu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.menu.dto.MenuRoleDTO;
import com.easy.system.menu.entity.MenuRole;
import com.easy.system.menu.vo.MenuRoleVo;

/**
 * 菜单权限-接口
 * @author 
 * @time 
 */
@Mapper
public interface MenuRoleMapper extends MapperDao<MenuRole> {
	
	List<MenuRoleVo> queryMenuRolePage(IPage<MenuRoleVo> page,@Param("param")MenuRoleDTO  param);

	List<MenuRoleVo> queryMenuRoleAll(@Param("param")MenuRoleDTO  param);

	MenuRoleVo queryMenuRoleByCondition(@Param("param")MenuRoleDTO  param);
	
}

