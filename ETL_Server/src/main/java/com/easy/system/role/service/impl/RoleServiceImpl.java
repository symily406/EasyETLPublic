package com.easy.system.role.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.enums.DataScopeEnum;
import com.spring.boot.enums.HttpEnum;
import com.spring.boot.exception.ServerException;
import com.spring.boot.ext.kit.sql.SqlKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.spring.boot.permissions.em.DataScopeTypeEmum;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.company.mapper.CompanyMapper;
import com.easy.system.company.vo.CompanyVo;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.org.mapper.OrgMapper;
import com.easy.system.org.vo.OrgVo;
import com.easy.system.role.dto.RoleDTO;
import com.easy.system.role.entity.Role;
import com.easy.system.role.entity.RoleDataPermission;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.role.mapper.RoleDataPermissionMapper;
import com.easy.system.role.mapper.RoleFunctionMapper;
import com.easy.system.role.mapper.RoleMapper;
import com.easy.system.role.service.IRoleService;
import com.easy.system.role.vo.RoleTreeVo;
import com.easy.system.role.vo.RoleVo;

/**
 * 角色-服务类
 *
 * @author
 * @time
 */
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role> implements IRoleService {

	@Autowired
	private CompanyMapper companyMapper;
	@Autowired
	private OrgMapper orgMapper;
	@Autowired
	private RoleFunctionMapper roleFunctionMapper;
	@Autowired
	private RoleDataPermissionMapper roleDataPermissionMapper;

	@Override
	public List<Role> queryRolesByStaffId(String staffId) {
		return baseMapper.queryRolesByStaffId(staffId);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean saveOrUpdateRole(Role role, List<RoleFunction> roleFunctions, String dataScopeStaff,
			String dataScopeOrgId) {
		try {
			String roleId = role.getrId();
			if (StringUtils.isBlank(roleId)) {
				roleId = idBulider();
			}
			role.setrId(roleId);
			role.insertOrUpdate();
			roleFunctionMapper.deleteAbsoluteWrapper(new LambdaQueryWrapper<RoleFunction>().in(RoleFunction::getrId, roleId));
			for (RoleFunction fun : roleFunctions) {
				fun.setrId(roleId);
				roleFunctionMapper.insert(fun);
			}

			roleDataPermissionMapper
					.deleteAbsoluteWrapper(new LambdaQueryWrapper<RoleDataPermission>().eq(RoleDataPermission::getRid, roleId));
			if (DataScopeEnum.getDataScopeEnum(role.getDataPermissionType()) == DataScopeEnum.DATA_SCOPE_CUSTOM) {
				if (StringUtils.isEmpty(dataScopeOrgId) && StringUtils.isEmpty(dataScopeStaff)) {
					throw new ServerException(HttpEnum.ERROR, "请选择数据权限");
				}
			}
			List<RoleDataPermission> list = new ArrayList<>();
			if (!StringUtils.isEmpty(dataScopeOrgId)) {
				for (String orgId : StringUtils.split(dataScopeOrgId, ",")) {
					RoleDataPermission dataPermission = new RoleDataPermission();
					dataPermission.setRid(roleId);
					dataPermission.setDataScopeType(DataScopeTypeEmum.ORG.getCode());
					dataPermission.setPermissionId(orgId);
					list.add(dataPermission);
				}
			}
			if (!StringUtils.isEmpty(dataScopeStaff)) {
				for (String staffId : StringUtils.split(dataScopeStaff, ",")) {
					RoleDataPermission dataPermission = new RoleDataPermission();
					dataPermission.setRid(roleId);
					dataPermission.setDataScopeType(DataScopeTypeEmum.USER.getCode());
					dataPermission.setPermissionId(staffId);
					list.add(dataPermission);
				}
			}
			roleDataPermissionMapper.insert(list);
		} catch (Exception e) {
			throw new ServerException(HttpEnum.ERROR, e.getMessage());
		}
		return true;
	}

	@Override
	public IPage<RoleVo> queryRolePage(IPage<RoleVo> page, RoleDTO param) {
		return page.setRecords(baseMapper.queryRolePage(page, param));
	}

	@Override
	public List<RoleVo> queryOrgRoles(RoleDTO param) {
		return baseMapper.queryRoleAll(param);
	}

	@Override
	public List<RoleTreeVo> queryRoleTree(CompanyDTO companyDTO, OrgDTO orgDTO, RoleDTO roleDTO) {
		List<CompanyVo> companyVos = companyMapper.queryCompanyAll(companyDTO);
		orgDTO.setOrgId(null);
		List<OrgVo> orgVos = orgMapper.queryOrgAll(orgDTO);

		List<RoleVo> roleVos = baseMapper.queryRoleAll(roleDTO);

		List<RoleDataPermission> roleDataPermissions = roleDataPermissionMapper
				.selectList(new LambdaQueryWrapper<RoleDataPermission>().in(RoleDataPermission::getRid,
						roleVos.stream().map(v -> v.getRId()).collect(Collectors.toList())));

		List<RoleTreeVo> re = new ArrayList<>();
		for (CompanyVo companyVo : companyVos) {
			RoleTreeVo vo = new RoleTreeVo();
			vo.setId(companyVo.getCompanyId());
			vo.setCompanyId(companyVo.getCompanyId());
			vo.setName(companyVo.getCompanyName());
			vo.setAddTime(companyVo.getAddTime());
			vo.setEnable(companyVo.getEnable());
			vo.setAllowEdit(companyVo.getAllowEdit());
			vo.setAllowDelete(companyVo.getAllowDelete());
			vo.setLeval(1);
			List<RoleTreeVo> childrenRoles = new ArrayList<>();
			List<RoleVo> roles = roleVos.stream().filter(r -> r.getCompanyId().equals(companyVo.getCompanyId()))
					.collect(Collectors.toList());
			for (RoleVo role : roles) {
				List<RoleDataPermission> permissions = roleDataPermissions.stream()
						.filter(v -> v.getRid().equals(role.getRId())).collect(Collectors.toList());
				RoleTreeVo r = new RoleTreeVo();
				r.setId(role.getRId());
				r.setName(role.getName());
				r.setCompanyId(role.getCompanyId());
				r.setOrgId(role.getOrgId());
				r.setAddTime(role.getAddTime());
				r.setAllowEdit(role.getAllowEdit());
				r.setAllowDelete(role.getAllowDelete());
				r.setEnable(role.getEnable());
				r.setCode(role.getCode());
				r.setLeval(3);
				r.setIndexPath(role.getIndexPath());
				r.setDataPermissionType(role.getDataPermissionType());
				r.setDataScopeOrgId(permissions.stream()
						.filter(v -> DataScopeTypeEmum.getTypeEnum(v.getDataScopeType()) == DataScopeTypeEmum.ORG)
						.map(v -> v.getPermissionId()).collect(Collectors.joining(",")));
				r.setDataScopeStaff(permissions.stream()
						.filter(v -> DataScopeTypeEmum.getTypeEnum(v.getDataScopeType()) == DataScopeTypeEmum.USER)
						.map(v -> v.getPermissionId()).collect(Collectors.joining(",")));
				childrenRoles.add(r);
			}
			vo.setChildren(childrenRoles);

			re.add(vo);
		}
		return re;
	}

	@Override
	public RoleVo queryRoleByCondition(RoleDTO param) {
		return baseMapper.queryRoleByCondition(param);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean deleteRoleById(String roleId) {
		baseMapper.deleteAbsoluteById(roleId);
		roleFunctionMapper
				.deleteAbsoluteWrapper(new LambdaQueryWrapper<RoleFunction>().eq(RoleFunction::getrId, roleId));
		return true;
	}

}

