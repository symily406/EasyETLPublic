package com.easy.system.menu.vo;

import java.io.Serializable;
import java.util.List;

import com.easy.system.menu.entity.Menu;

public class MenuTreeVo extends Menu implements Serializable {
	
	private static final long serialVersionUID = 1096994568553785911L;
	
	private String parentMenuName;

	public String getParentMenuName() {
		return parentMenuName;
	}

	public void setParentMenuName(String parentMenuName) {
		this.parentMenuName = parentMenuName;
	}

	private List<String> roles;
	
	private List<MenuTreeVo> children;
	
	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public List<MenuTreeVo> getChildren() {
		return children;
	}

	public void setChildren(List<MenuTreeVo> children) {
		this.children = children;
	}
}

