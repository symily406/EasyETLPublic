package com.easy.system.staff.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.staff.dto.StaffDTO;
import com.easy.system.staff.entity.Staff;
import com.easy.system.staff.entity.StaffInfo;
import com.easy.system.staff.vo.StaffVo;

/**
 * 用户表-服务类
 * 
 * @author
 * @time
 */

public interface IStaffService extends IBaseService<Staff> {
	
	public void updateLogin(String staffId,String loginCode,int loginNum);
	
	public boolean updatePassword(Staff staff);
	
	StaffVo userLogin(String userName);
	
	StaffVo userInfoRefresh(String staffId);
	
	public StaffVo queryStaffById(StaffDTO param);

	public boolean saveOrUpdateStaff(Staff staff,StaffInfo staffInfo,List<String> roles,List<String> dutyIds);

	IPage<StaffVo> queryStaffPage(IPage<StaffVo> page, StaffDTO param);

	List<StaffVo> queryStaffAll(StaffDTO param);

	public StaffVo queryStaffByCondition(StaffDTO param);
	
}

