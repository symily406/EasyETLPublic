package com.easy.system.staff.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.staff.dto.StaffRoleDTO;
import com.easy.system.staff.entity.StaffRole;
import com.easy.system.staff.vo.StaffRoleVo;

/**
 * 角色用户关联-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface StaffRoleMapper extends MapperDao<StaffRole> {
	
	List<String> queryStaffRole(String staffId);

	List<StaffRoleVo> queryStaffRolePage(IPage<StaffRoleVo> page, @Param("param") StaffRoleDTO param);

	List<StaffRoleVo> queryStaffRoleAll(@Param("param") StaffRoleDTO param);

	StaffRoleVo queryStaffRoleByCondition(@Param("param") StaffRoleDTO param);
	
}

