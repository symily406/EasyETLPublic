package com.easy.system.auth.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.easy.run.cache.CacheManagement;
import org.aspectj.bridge.MessageWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spring.boot.auth.IAuth;
import com.spring.boot.enums.DataScopeEnum;
import com.spring.boot.ext.plugin.mybatis.utils.MyBatisUtils;
import com.spring.boot.permissions.em.DataScopeTypeEmum;
import com.spring.boot.permissions.vo.DataPermissionVO;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.org.entity.Org;
import com.easy.system.org.mapper.OrgMapper;
import com.easy.system.org.vo.OrgVo;
import com.easy.system.role.entity.RoleDataPermission;
import com.easy.system.role.mapper.RoleDataPermissionMapper;
import com.easy.system.role.mapper.RoleMapper;
import com.easy.system.role.vo.RoleVo;
import com.easy.system.staff.entity.Staff;
import com.easy.system.staff.mapper.StaffMapper;
import com.easy.system.staff.mapper.StaffRoleMapper;

@Service("auth")
public class AuthImpl implements IAuth {

	@Autowired
	private StaffRoleMapper staffRoleMapper;
	@Autowired
	private RoleMapper roleMapper;
	@Autowired
	private RoleDataPermissionMapper roleDataPermissionMapper;
	@Autowired
	private StaffMapper staffMapper;
	@Autowired
	private OrgMapper orgMapper;

	@Override
	public List<String> queryStaffPermissions(String staffId, String loginType) {
		List<String> roles = CacheManagement.getStaffPermissions(staffId);
		if (!ObjectUtils.isEmpty(roles)) {
			return roles;
		}
		roles = staffRoleMapper.queryStaffRole(staffId);
		CacheManagement.setStaffPermissions(staffId, roles);
		return roles;
	}

	@Override
	public List<String> queryStaffRoleCode(String staffId, String loginType) {
		List<String> roleCodes = CacheManagement.getStaffRoleCode(staffId);
		if (CollectionUtils.isEmpty(roleCodes)) {
			List<RoleVo> list = roleMapper.queryStaffRole(staffId);
			roleCodes = new ArrayList<String>();
			for (RoleVo roleVo : list) {
				roleCodes.add(roleVo.getCode());
			}
			CacheManagement.setStaffRoleCode(staffId, roleCodes);
		}
		return roleCodes;
	}

	@Override
	public DataPermissionVO getDataPermission(String staffId,String orgId,String companyId) {
		DataPermissionVO vo  = new DataPermissionVO();
		List<RoleVo> list = roleMapper.queryStaffRole(staffId);
		if (ObjectUtils.isEmpty(list)) {
			vo.setDataScopeEnum(DataScopeEnum.DATA_SCOPE_SELF);
			vo.setStaffids(Arrays.asList(staffId));
			return vo;
		}
		list.sort(Comparator.comparing(RoleVo::getDataPermissionType).reversed());
		vo.setDataScopeEnum(DataScopeEnum.getDataScopeEnum(list.get(0).getDataPermissionType()));

		List<String> staffids = new ArrayList<>();
		List<String> orgCodes = new ArrayList<>();
		for (RoleVo roleVo : list) {
			switch (DataScopeEnum.getDataScopeEnum(roleVo.getDataPermissionType())) {
			case DATA_SCOPE_CUSTOM:
				List<RoleDataPermission> roleDataPermissions = roleDataPermissionMapper
						.selectList(new LambdaQueryWrapper<RoleDataPermission>().in(RoleDataPermission::getRid,
								list.stream().map(v -> v.getRId()).collect(Collectors.toList())));
				staffids.addAll(roleDataPermissions.stream()
						.filter(v -> DataScopeTypeEmum.getTypeEnum(v.getDataScopeType()) == DataScopeTypeEmum.USER)
						.map(v -> v.getPermissionId()).collect(Collectors.toList()));
				staffids.add(staffId);
				orgCodes.addAll(roleDataPermissions.stream()
						.filter(v -> DataScopeTypeEmum.getTypeEnum(v.getDataScopeType()) == DataScopeTypeEmum.ORG)
						.map(v -> v.getPermissionId()).collect(Collectors.toList()));
				orgCodes.add(orgId);
				break;
			case DATA_SCOPE_DEPT_AND_CHILD:
				OrgDTO dto = new OrgDTO();
				dto.setCompanyId(companyId);
				List<OrgVo> orgs = orgMapper.queryOrgAll(dto);
				orgCodes.addAll(orgs.stream().filter(v -> v.getOrgPath().indexOf(orgId) > -1)
						.map(v -> v.getOrgId()).collect(Collectors.toList()));
				orgCodes.add(orgId);
				break;
			case DATA_SCOPE_DEPT:
				orgCodes.add(orgId);
				break;
			case DATA_SCOPE_SELF:
				staffids.add(staffId);
				break;
			default:
				break;
			}
		}
		vo.setStaffids(staffids.stream().distinct().collect(Collectors.toList()));
		vo.setOrgIds(orgCodes.stream().distinct().collect(Collectors.toList()));
		vo.setUserOrgId(orgId);
		vo.setUserId(staffId);
		return vo;
	}
}

