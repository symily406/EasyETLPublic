package com.easy.etl.dbSource.dto;

import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.spring.boot.ext.kit.StrKit;

/**
*  数据源-数据传输对象实体类
 * @author 邵勇
 * @time 2024-01-17
 */
public class DbSourceDTO extends DbSource {

	private String searchKey;

	private String projectId;

	private String addUserId;

	private Integer isCatalog;

	private Integer isScheam;

	private Integer isAccount;

	private Integer isPassword;

	private String dbSourceOpsAction;

	public String getSearchKey() {
		return searchKey;
	}

	public void setSearchKey(String searchKey) {
		this.searchKey = searchKey;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	@Override
	public String getAddUserId() {
		return addUserId;
	}

	@Override
	public void setAddUserId(String addUserId) {
		this.addUserId = addUserId;
	}

	public Integer getIsCatalog() {
		return isCatalog;
	}

	public void setIsCatalog(Integer isCatalog) {
		this.isCatalog = isCatalog;
	}

	public Integer getIsScheam() {
		return isScheam;
	}

	public void setIsScheam(Integer isScheam) {
		this.isScheam = isScheam;
	}

	public Integer getIsAccount() {
		return isAccount;
	}

	public void setIsAccount(Integer isAccount) {
		this.isAccount = isAccount;
	}

	public Integer getIsPassword() {
		return isPassword;
	}

	public void setIsPassword(Integer isPassword) {
		this.isPassword = isPassword;
	}

	public String getDbSourceOpsAction() {
		return dbSourceOpsAction;
	}

	public void setDbSourceOpsAction(String dbSourceOpsAction) {
		this.dbSourceOpsAction = dbSourceOpsAction;
	}
}

