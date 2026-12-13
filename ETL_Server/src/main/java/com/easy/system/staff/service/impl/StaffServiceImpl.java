package com.easy.system.staff.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.enums.UserTypeEnum;
import com.spring.boot.ext.kit.sql.SqlKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.easy.system.company.entity.Company;
import com.easy.system.company.mapper.CompanyMapper;
import com.easy.system.staff.dto.StaffDTO;
import com.easy.system.staff.entity.Staff;
import com.easy.system.staff.entity.StaffDuty;
import com.easy.system.staff.entity.StaffInfo;
import com.easy.system.staff.entity.StaffRole;
import com.easy.system.staff.mapper.StaffDutyMapper;
import com.easy.system.staff.mapper.StaffInfoMapper;
import com.easy.system.staff.mapper.StaffMapper;
import com.easy.system.staff.mapper.StaffRoleMapper;
import com.easy.system.staff.service.IStaffService;
import com.easy.system.staff.vo.StaffVo;

/**
 * 用户表-服务类
 *
 * @author
 * @time
 */
@Service
public class StaffServiceImpl extends BaseServiceImpl<StaffMapper, Staff> implements IStaffService {

	@Autowired
	private StaffRoleMapper staffRoleMapper;

	@Autowired
	private StaffInfoMapper staffInfoMapper;

	@Autowired
	private StaffDutyMapper staffDutyMapper;

	@Autowired
	private CompanyMapper companyMapper;

	@Override
	public void updateLogin(String staffId, String loginCode, int loginNum) {
		Staff staff = new Staff();
		staff.setStaffId(staffId);
		staff.setLoginCode(loginCode);
		staff.setLoginNum(loginNum);
		baseMapper.updateById(staff);
	}

	public boolean updatePassword(Staff staff) {
		return staff.updateById();
	}

	@Override
	public StaffVo userLogin(String userName) {
		return baseMapper.userLogin(userName);
	}

	@Override
	public StaffVo userInfoRefresh(String staffId) {
		return baseMapper.userInfoRefresh(staffId);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean saveOrUpdateStaff(Staff staff, StaffInfo staffInfo, List<String> roles, List<String> dutyIds) {
		if (StringUtils.isBlank(staff.getStaffId())) {
			staff.setStaffId(idBulider());
			staff.setUserType(UserTypeEnum.getUserTypeEnum(staff.getUserType()).getAddType());
		}
		Company company = companyMapper.selectById(staff.getCompanyId());
		staffRoleMapper.deleteAbsoluteWrapper(
				new LambdaQueryWrapper<StaffRole>().eq(StaffRole::getStaffId, staff.getStaffId()));

		staffDutyMapper.deleteAbsoluteWrapper(
				new LambdaQueryWrapper<StaffDuty>()
				.eq(StaffDuty::getStaffId, staff.getStaffId())
			);
		if (roles != null && !roles.isEmpty()) {
			for (String role : roles) {
				StaffRole staffRole = new StaffRole();
				staffRole.setStaffId(staff.getStaffId());
				staffRole.setRoleId(role);
				staffRole.insert();
			}
		}

		if (dutyIds != null && !dutyIds.isEmpty()) {
			for (String dutyId : dutyIds) {
				StaffDuty duty = new StaffDuty();
				duty.setStaffId(staff.getStaffId());
				duty.setDutyId(dutyId);
				duty.insert();
			}
		}

		staffInfo.setStaffId(staff.getStaffId());
		staffInfo.insertOrUpdate();

		staff.setLeval(company.getLeval());

		return saveOrUpdate(staff);
	}

	@Override
	public IPage<StaffVo> queryStaffPage(IPage<StaffVo> page, StaffDTO param) {
		return page.setRecords(baseMapper.queryStaffPage(page, param));
	}

	@Override
	public List<StaffVo> queryStaffAll(StaffDTO param) {
		return baseMapper.queryStaffAll(param);
	}

	@Override
	public StaffVo queryStaffByCondition(StaffDTO param) {
		return baseMapper.queryStaffByCondition(param);
	}

	@Override
	public StaffVo queryStaffById(StaffDTO param) {
		return baseMapper.queryStaffById(param);
	}

}

