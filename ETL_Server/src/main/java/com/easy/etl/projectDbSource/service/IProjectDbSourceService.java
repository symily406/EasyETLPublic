package com.easy.etl.projectDbSource.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.projectDbSource.dto.ProjectDbSourceDTO;
import com.easy.etl.projectDbSource.entity.ProjectDbSource;
import com.easy.etl.projectDbSource.vo.ProjectDbSourceVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 引用的数据源-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IProjectDbSourceService extends IBaseService<ProjectDbSource> {

	public boolean saveOrUpdateProjectDbSource(String dbJson);

	IPage<ProjectDbSourceVo> queryProjectDbSourcePage(IPage<ProjectDbSourceVo> page, ProjectDbSourceDTO param);

	List<ProjectDbSourceVo> queryProjectDbSourceAll( ProjectDbSourceDTO param);

	boolean deleteProjectDbSourceById(String quoteId);

}

