package com.easy.system.role.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotEmpty;

import com.easy.run.cache.CacheManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.boot.enums.UserTypeEnum;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.menu.dto.MenuDTO;
import com.easy.system.menu.dto.MenuRoleDTO;
import com.easy.system.menu.service.IMenuService;
import com.easy.system.menu.vo.MenuCompanyVo;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.role.dto.RoleDTO;
import com.easy.system.role.dto.RoleFunctionDTO;
import com.easy.system.role.entity.Role;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.role.service.IRoleFunctionService;
import com.easy.system.role.service.IRoleService;
import com.easy.system.role.vo.RoleFunctionVo;
import com.easy.system.role.vo.RoleTreeVo;
import com.easy.system.role.vo.RoleVo;
import com.easy.system.staff.service.IStaffService;
import com.easy.etl.core.controller.BaseController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;

/**
 * 角色-控制器
 *
 * @author
 * @time
 *
 */
@Validated
@RestController
@RequestMapping(value = "/admin/system/role")
public class RoleController extends BaseController {

	@Autowired
	private IRoleService roleService;

	@Autowired
	private IMenuService menuService;

	@Autowired
	private IRoleFunctionService roleFunctionService;

	@Autowired
	private IStaffService staffService;

	@SaCheckLogin
	@DebugAnnotation(desc = "获取角色列表")
	@GetMapping(value = "/queryList")
	public ApiResult<CompanyDTO> queryList(CompanyDTO companyDTO, RoleFunctionDTO fun) {
		return ApiResult.ok(companyDTO);
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "角色-保存或修改")
	@PostMapping(value = "/saveOrUpdate")
	@SaCheckPermission(value = { "admin:system:role:add", "admin:system:role:edit" }, mode = SaMode.OR)
	public ApiResult saveOrUpdate(@Validated Role role, @NotEmpty(message = "角色对应的菜单权限不能为空") String menus,
			String dataScopeStaff, String dataScopeOrgId) {
		if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
			return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
		}
		List<RoleFunction> roleFunctions = JsonKit.parseList(menus, RoleFunction.class);
		if (roleService.saveOrUpdateRole(role, roleFunctions, dataScopeStaff, dataScopeOrgId)) {
			CacheManagement.clearMenuRolePermissions();
			return ApiResult.ok(role);
		}
		return ApiResult.fail("更新失败");
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "部门-角色")
	@GetMapping(value = "/queryOrgRoles")
	@SaCheckPermission(value = { "admin:system:role:queryAll" })
	public ApiResult<List<RoleVo>> queryOrgRoles(RoleDTO roleDTO) {
		roleDTO.setOrgId(null);
		roleDTO.setCompanyId(null);
		if (UserTypeEnum.getUserTypeEnum(getLoginUser().getUserType()) != UserTypeEnum.SUPER_ADMIN) {
			roleDTO.setOrgId(getLoginUser().getOrgId());
			roleDTO.setCompanyId(getLoginUser().getCompanyId());
		}
		List<RoleVo> list = roleService.queryOrgRoles(roleDTO);
		return ApiResult.ok(list);
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "角色- 权限")
	@GetMapping(value = "/queryAll")
	@SaCheckPermission(value = { "admin:system:role:queryAll",
			"admin:system:flowable:workflow:process:designer" }, mode = SaMode.OR)
	public ApiResult<List<RoleTreeVo>> queryAll(CompanyDTO companyDTO, OrgDTO orgDTO, RoleDTO roleDTO) {
		orgDTO.setOrgId(null);
		orgDTO.setCompanyId(null);
		roleDTO.setOrgId(null);
		roleDTO.setCompanyId(null);
		companyDTO.setOrgId(null);
		companyDTO.setCompanyId(null);
		if (UserTypeEnum.getUserTypeEnum(getLoginUser().getUserType()) != UserTypeEnum.SUPER_ADMIN) {
			orgDTO.setOrgId(getLoginUser().getOrgId());
			orgDTO.setCompanyId(getLoginUser().getCompanyId());
			roleDTO.setOrgId(getLoginUser().getOrgId());
			roleDTO.setCompanyId(getLoginUser().getCompanyId());
			companyDTO.setOrgId(getLoginUser().getOrgId());
			companyDTO.setCompanyId(getLoginUser().getCompanyId());
		}
		List<RoleTreeVo> list = roleService.queryRoleTree(companyDTO, orgDTO, roleDTO);
		return ApiResult.ok(list);
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "角色- 权限树")
	@GetMapping(value = "/queryRoleTree")
	@SaCheckPermission(value = { "admin:system:role:queryRoleTree" })
	public ApiResult<Map<String, Object>> queryRoleTree(MenuDTO menu, MenuRoleDTO menuRole,
			RoleFunctionDTO roleFunctionDTO) {
		menuRole.setCompanyId(null);
		menuRole.setOrgId(null);
		menuRole.setCompanyId(null);
		menuRole.setOrgId(null);
		if (UserTypeEnum.getUserTypeEnum(getLoginUser().getUserType()) != UserTypeEnum.SUPER_ADMIN) {
			menuRole.setCompanyId(getLoginUser().getCompanyId());
			menuRole.setOrgId(getLoginUser().getOrgId());
			menuRole.setCompanyId(getLoginUser().getCompanyId());
			menuRole.setOrgId(getLoginUser().getOrgId());
		}
		List<MenuCompanyVo> menus = menuService.menuRoleTree(menu, menuRole);
		List<RoleFunctionVo> funs = roleFunctionService.queryRoleFunctionAll(roleFunctionDTO);
		Map<String, Object> re = new HashMap<>();
		re.put("menus", menus);
		re.put("funs", funs);
		return ApiResult.ok(re);
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "角色- 根据主键返回")
	@GetMapping(value = "/getById")
	@SaCheckPermission(value = { "admin:system:role:getById" })
	public ApiResult<Role> getById(@NotEmpty(message = "主键不能为空") String rId) {
		return ApiResult.ok(roleService.getById(rId));
	}

	@SaCheckLogin
	@DebugAnnotation(desc = "角色- 根据主键删除")
	@GetMapping(value = "/deleteById")
	@SaCheckPermission(value = { "admin:system:role:deleteById" })
	public ApiResult deleteById(@NotEmpty(message = "主键不能为空") String rId) {
		if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
			return ApiResult.fail("当前帐号为演示帐号,不能执行删除操作!!");
		}
		roleService.deleteRoleById(rId);
		CacheManagement.clearMenuRolePermissions();
		return ApiResult.ok();
	}
}

