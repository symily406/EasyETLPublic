package com.easy.system.staff.dto;

import com.easy.system.staff.entity.Staff;

/**
 * 用户表-数据传输对象实体类
 *
 * @author
 * @time
 */
public class StaffDTO extends Staff {
	
	private static final long serialVersionUID = -8722073415836271227L;

	private String queryCompanyId;

	private String queryOrgId;

	private Integer orgType;

	public String getQueryCompanyId() {
		return queryCompanyId;
	}

	public void setQueryCompanyId(String queryCompanyId) {
		this.queryCompanyId = queryCompanyId;
	}

	public String getQueryOrgId() {
		return queryOrgId;
	}

	public void setQueryOrgId(String queryOrgId) {
		this.queryOrgId = queryOrgId;
	}

	public Integer getOrgType() {
		return orgType;
	}

	public void setOrgType(Integer orgType) {
		this.orgType = orgType;
	}
}

