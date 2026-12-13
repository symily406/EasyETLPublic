package com.easy.system.file.dto;

import java.util.List;

import com.spring.boot.ext.kit.StrKit;
import com.easy.system.file.entity.UserResources;

/**
 * 用户资源-数据传输对象实体类
 * 
 * @author
 * @time
 */
public class UserResourcesDTO extends UserResources {

	private static final long serialVersionUID = -2892020638615146144L;

	private List<String> queryFileTypes;

	public List<String> getQueryFileTypes() {
		return queryFileTypes;
	}

	public void setQueryFileTypes(List<String> queryFileTypes) {
		this.queryFileTypes = queryFileTypes;
	}

}

