package com.easy.system.role.entity;

import org.hibernate.validator.constraints.Length;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

/**
 * 角色数据权限-实体类
 * 
 * @table TD_ROLE_DATA_PERMISSION
 * @author 邵勇
 * @time 2025-10-08
 */
@TableName(value = "TD_ROLE_DATA_PERMISSION", autoResultMap = true)
public class RoleDataPermission extends Model<RoleDataPermission> {

	private static final long serialVersionUID = 1492831266398250588L;

	@TableId(value = "DATA_PERMISSION_ID", type = IdType.ASSIGN_ID)
	private String dataPermissionId;
	
	@TableField(value = "R_ID")
	private String rid;

	@TableField(value = "DATA_SCOPE_TYPE")
	private Integer dataScopeType;
	
	@TableField(value = "PERMISSION_ID")
	private String permissionId;

	public RoleDataPermission() {
		super();
	}

	public String getDataPermissionId() {
		return dataPermissionId;
	}

	public void setDataPermissionId(String dataPermissionId) {
		this.dataPermissionId = dataPermissionId;
	}

	public Integer getDataScopeType() {
		return dataScopeType;
	}

	public void setDataScopeType(Integer dataScopeType) {
		this.dataScopeType = dataScopeType;
	}

	public String getPermissionId() {
		return permissionId;
	}

	public void setPermissionId(String permissionId) {
		this.permissionId = permissionId;
	}

	public String getRid() {
		return rid;
	}

	public void setRid(String rid) {
		this.rid = rid;
	}

}

