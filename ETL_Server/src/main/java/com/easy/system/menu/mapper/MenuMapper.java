package com.easy.system.menu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.menu.dto.MenuDTO;
import com.easy.system.menu.entity.Menu;
import com.easy.system.menu.vo.StaffMenuVo;
import com.easy.system.menu.vo.MenuVo;

/**
 * 系统菜单-接口
 * @author 
 * @time 
 */
@Mapper
public interface MenuMapper extends MapperDao<Menu> {
	
	List<StaffMenuVo> queryMenuPage(IPage<StaffMenuVo> page,@Param("param")MenuDTO  param);

	List<MenuVo> queryMenuAll(@Param("param")MenuDTO  param);

	StaffMenuVo queryMenuByCondition(@Param("param")MenuDTO  param);
	
}

