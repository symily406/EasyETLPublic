package com.easy.system.staff.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.staff.dto.StaffInfoDTO;
import com.easy.system.staff.entity.StaffInfo;
import com.easy.system.staff.vo.StaffInfoVo;

/**
 * 用户信息-服务类
 * @author 
 * @time 
 */
public interface  IStaffInfoService extends IBaseService<StaffInfo> {

	public boolean saveOrUpdateStaffInfo(StaffInfo staffInfo);

	IPage<StaffInfoVo> queryStaffInfoPage(IPage<StaffInfoVo> page,StaffInfoDTO param);

	List<StaffInfoVo> queryStaffInfoAll(StaffInfoDTO param);

	public StaffInfoVo queryStaffInfoByCondition(StaffInfoDTO param);
	
}

