package com.easy.system.file.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.file.dto.UserResourcesDTO;
import com.easy.system.file.entity.UserResources;
import com.easy.system.file.vo.UserResourcesVo;

/**
 * 用户资源-服务类
 * @author 
 * @time 
 */
public interface  IUserResourcesService extends IBaseService<UserResources> {

	public boolean saveOrUpdateUserResources(UserResources userResources);

	IPage<UserResourcesVo> queryUserResourcesPage(IPage<UserResourcesVo> page,UserResourcesDTO param);

	List<UserResourcesVo> queryUserResourcesAll(UserResourcesDTO param);

	public UserResourcesVo queryUserResourcesByCondition(UserResourcesDTO param);
	
	public boolean deleteResourcesById(String id);
	
}

