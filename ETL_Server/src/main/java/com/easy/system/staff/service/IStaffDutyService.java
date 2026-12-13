package com.easy.system.staff.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.staff.dto.StaffDutyDTO;
import com.easy.system.staff.entity.StaffDuty;
import com.easy.system.staff.vo.StaffDutyVo;

/**
 * 用户岗位-服务类
 * @author 
 * @time 
 */
public interface  IStaffDutyService extends IBaseService<StaffDuty> {

	public boolean saveOrUpdateStaffDuty(StaffDuty staffDuty);

	IPage<StaffDutyVo> queryStaffDutyPage(IPage<StaffDutyVo> page,StaffDutyDTO param);

	List<StaffDutyVo> queryStaffDutyAll(StaffDutyDTO param);

	public StaffDutyVo queryStaffDutyByCondition(StaffDutyDTO param);
	
}

