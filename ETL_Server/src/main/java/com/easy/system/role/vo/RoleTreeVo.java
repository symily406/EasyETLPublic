package com.easy.system.role.vo;

import java.util.List;

import com.easy.etl.core.entity.BaseEntity;

/**
 * 权限树
 * 
 * @author
 */
public class RoleTreeVo extends BaseEntity {
	
	private static final long serialVersionUID = 8804535491763668539L;
	
	private String id;
	
	private String name;

	private String code;

	private String companyId;
	
	private String orgId;
	
	private Integer leval;

	private String indexPath;

	private boolean disabled;

	private Integer dataPermissionType = -1;

	private List<RoleTreeVo> children;

	private String dataScopeStaff;

	private String dataScopeOrgId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}

	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
	}

	public Integer getLeval() {
		return leval;
	}

	public void setLeval(Integer leval) {
		this.leval = leval;
	}

	public List<RoleTreeVo> getChildren() {
		return children;
	}

	public void setChildren(List<RoleTreeVo> children) {
		this.children = children;
	}

	public String getIndexPath() {
		return indexPath;
	}

	public void setIndexPath(String indexPath) {
		this.indexPath = indexPath;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public boolean isDisabled() {
		if (getLeval() == 3) {
			return false;
		}
		return true;
	}

	public void setDisabled(boolean disabled) {
		this.disabled = disabled;
	}

	public Integer getDataPermissionType() {
		return dataPermissionType;
	}

	public void setDataPermissionType(Integer dataPermissionType) {
		this.dataPermissionType = dataPermissionType;
	}

	public String getDataScopeStaff() {
		return dataScopeStaff;
	}

	public void setDataScopeStaff(String dataScopeStaff) {
		this.dataScopeStaff = dataScopeStaff;
	}

	public String getDataScopeOrgId() {
		return dataScopeOrgId;
	}

	public void setDataScopeOrgId(String dataScopeOrgId) {
		this.dataScopeOrgId = dataScopeOrgId;
	}
	
}

