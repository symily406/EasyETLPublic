package com.easy.system.duty.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.duty.dto.DutyDTO;
import com.easy.system.duty.entity.Duty;
import com.easy.system.duty.vo.DutyVo;

/**
 * 岗位管理-服务类
 * @author 
 * @time 
 */
public interface  IDutyService extends IBaseService<Duty> {
	
	public Duty queryDutyByStaffId(String staffId);
	
	public boolean saveOrUpdateDuty(Duty duty);

	IPage<DutyVo> queryDutyPage(IPage<DutyVo> page,DutyDTO param);

	List<DutyVo> queryDutyAll(DutyDTO param);

	public DutyVo queryDutyByCondition(DutyDTO param);
	
}

