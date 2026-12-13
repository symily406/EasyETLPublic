package com.easy.system.duty.dto;

import com.spring.boot.ext.kit.StrKit;
import com.easy.system.duty.entity.Duty;

/**
 * 岗位管理-数据传输对象实体类
 * 
 * @author
 * @time
 */
public class DutyDTO extends Duty {

	private static final long serialVersionUID = -7595040731440970149L;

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

