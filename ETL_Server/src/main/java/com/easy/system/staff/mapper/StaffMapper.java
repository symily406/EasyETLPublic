package com.easy.system.staff.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.staff.dto.StaffDTO;
import com.easy.system.staff.entity.Staff;
import com.easy.system.staff.vo.StaffVo;

/**
 * 用户表-接口
 *
 * @author
 * @time
 */
@Mapper
public interface StaffMapper extends MapperDao<Staff> {

	@InterceptorIgnore(tenantLine = "true")
	StaffVo userLogin(String userName);

	@InterceptorIgnore(tenantLine = "true")
	StaffVo userInfoRefresh(String staffId);

	StaffVo queryStaffById(@Param("param") StaffDTO param);

	@DataPermission(tableName = "TD_STAFF", tableAlias = "D")
	List<StaffVo> queryStaffPage(IPage<StaffVo> page, @Param("param") StaffDTO param);

	@DataPermission(tableName = "TD_STAFF", tableAlias = "D")
	List<StaffVo> queryStaffAll(@Param("param") StaffDTO param);

	@DataPermission(tableName = "TD_STAFF", tableAlias = "D")
	StaffVo queryStaffByCondition(@Param("param") StaffDTO param);
	
}

