package com.easy.system.menu.vo;

import java.io.Serializable;
import java.util.List;

public class StaffMenuVo implements Serializable{
	
	private static final long serialVersionUID = 3779781338696390216L;

	private String id;

	private String pid;

	private String menuName;
	
	private String title;
	
	private String routePath;
	
	private String pageName;
	
	private String url;
	
	private String icon;
	
	private boolean isMenu;
	
	private boolean isClose;
	
	private boolean isExternal;
	
	private boolean isHidden;
	
	private List<StaffMenuVo> children;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPid() {
		return pid;
	}

	public void setPid(String pid) {
		this.pid = pid;
	}

	public String getMenuName() {
		return menuName;
	}

	public void setMenuName(String menuName) {
		this.menuName = menuName;
	}
	
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getRoutePath() {
		return routePath;
	}

	public void setRoutePath(String routePath) {
		this.routePath = routePath;
	}

	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}

	public boolean getIsMenu() {
		return isMenu;
	}
	
	public void setIsMenu(Boolean isMenu) {
		this.isMenu = isMenu;
	}

	public boolean getIsClose() {
		return isClose;
	}

	public void setIsClose(Boolean isClose) {
		this.isClose = isClose;
	}

	public boolean getIsExternal() {
		return isExternal;
	}

	public void setIsExternal(Boolean isExternal) {
		this.isExternal = isExternal;
	}

	public boolean getIsHidden() {
		return isHidden;
	}

	public void setIsHidden(Boolean isHidden) {
		this.isHidden=isHidden;
	}

	public List<StaffMenuVo> getChildren() {
		return children;
	}

	public void setChildren(List<StaffMenuVo> children) {
		this.children = children;
	}
	
}

