package com.easy.system.company.dto;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;

/**
 * 初始化企业
 * 
 * @author
 *
 */
public class InitCompanyDTO implements Serializable {

	private static final long serialVersionUID = 5556383098465727480L;

	private String companyId;
	
	private String initOrgFullName;
	
	private String initOrgName;
	
	private String initOrgCode;
	
	private String initRoleCode;
	
	private String initRoleName;
	
	private String initUserName;
	
	private String initPassword;
	
	private String initConfirmPassword;
	
	private String initExpireTime;
	
	private String initName;
	
	private String initPhone;
	
	private Integer initSex;

	private String initSalt;

	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}

	public String getInitOrgFullName() {
		return initOrgFullName;
	}

	public void setInitOrgFullName(String initOrgFullName) {
		this.initOrgFullName = initOrgFullName;
	}

	public String getInitOrgName() {
		return initOrgName;
	}

	public void setInitOrgName(String initOrgName) {
		this.initOrgName = initOrgName;
	}

	public String getInitOrgCode() {
		return initOrgCode;
	}

	public void setInitOrgCode(String initOrgCode) {
		this.initOrgCode = initOrgCode;
	}

	public String getInitRoleCode() {
		return initRoleCode;
	}

	public void setInitRoleCode(String initRoleCode) {
		this.initRoleCode = initRoleCode;
	}

	public String getInitRoleName() {
		return initRoleName;
	}

	public void setInitRoleName(String initRoleName) {
		this.initRoleName = initRoleName;
	}

	public String getInitUserName() {
		return initUserName;
	}

	public void setInitUserName(String initUserName) {
		this.initUserName = initUserName;
	}

	public String getInitPassword() {
		return initPassword;
	}

	public void setInitPassword(String initPassword) {
		this.initPassword = initPassword;
	}

	public String getInitConfirmPassword() {
		return initConfirmPassword;
	}

	public void setInitConfirmPassword(String initConfirmPassword) {
		this.initConfirmPassword = initConfirmPassword;
	}

	public String getInitExpireTime() {
		return initExpireTime;
	}

	public void setInitExpireTime(String initExpireTime) {
		this.initExpireTime = initExpireTime;
	}

	public String getInitName() {
		return initName;
	}

	public void setInitName(String initName) {
		this.initName = initName;
	}

	public String getInitPhone() {
		return initPhone;
	}

	public void setInitPhone(String initPhone) {
		this.initPhone = initPhone;
	}

	public Integer getInitSex() {
		return initSex;
	}

	public void setInitSex(Integer initSex) {
		this.initSex = initSex;
	}

	public String getInitSalt() {
		return initSalt;
	}

	public void setInitSalt(String initSalt) {
		this.initSalt = initSalt;
	}

}

