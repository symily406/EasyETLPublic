package com.easy.etl.project.dto;

import com.easy.etl.project.entity.Project;
import com.spring.boot.ext.kit.StrKit;

/**
*  项目管理-数据传输对象实体类
 * @author 邵勇
 * @time 2024-01-17
 */
public class ProjectDTO extends Project {
	private String projectStaffId;

	public String getProjectStaffId() {
		return projectStaffId;
	}

	public void setProjectStaffId(String projectStaffId) {
		this.projectStaffId = projectStaffId;
	}
}

