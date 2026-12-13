package com.easy.system.staff.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.staff.dto.StaffDutyDTO;
import com.easy.system.staff.entity.StaffDuty;
import com.easy.system.staff.vo.StaffDutyVo;

/**
 * 用户岗位-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface StaffDutyMapper extends MapperDao<StaffDuty> {

	List<StaffDutyVo> queryStaffDutyPage(IPage<StaffDutyVo> page, @Param("param") StaffDutyDTO param);

	List<StaffDutyVo> queryStaffDutyAll(@Param("param") StaffDutyDTO param);

	StaffDutyVo queryStaffDutyByCondition(@Param("param") StaffDutyDTO param);
	
}

