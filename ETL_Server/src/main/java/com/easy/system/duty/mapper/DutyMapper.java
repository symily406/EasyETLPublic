package com.easy.system.duty.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.duty.dto.DutyDTO;
import com.easy.system.duty.entity.Duty;
import com.easy.system.duty.vo.DutyVo;

/**
 * 岗位管理-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface DutyMapper extends MapperDao<Duty> {

	List<DutyVo> queryDutyByStaffId(String staffId);

	@DataPermission(tableName = "TD_DUTY", tableAlias = "D")
	List<DutyVo> queryDutyPage(IPage<DutyVo> page, @Param("param") DutyDTO param);

	@DataPermission(tableName = "TD_DUTY", tableAlias = "D")
	List<DutyVo> queryDutyAll(@Param("param") DutyDTO param);

	@DataPermission(tableName = "TD_DUTY", tableAlias = "D")
	DutyVo queryDutyByCondition(@Param("param") DutyDTO param);
	
}

