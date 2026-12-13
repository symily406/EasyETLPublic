package com.easy.system.role.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.role.entity.RoleDataPermission;

/**
 * 角色数据权限-接口
 * 
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface RoleDataPermissionMapper extends MapperDao<RoleDataPermission> {

}

