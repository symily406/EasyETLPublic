package com.easy.system.indexPage.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.indexPage.dto.IndexPageDTO;
import com.easy.system.indexPage.entity.IndexPage;
import com.easy.system.indexPage.vo.IndexPageVo;

/**
 * 系统首页-服务类
 * @author 
 * @time 
 */
public interface  IIndexPageService extends IBaseService<IndexPage> {

	public boolean saveOrUpdateindexPage(IndexPage systemIndexPage);

	IPage<IndexPageVo> queryindexPagePage(IPage<IndexPageVo> page,IndexPageDTO param);

	List<IndexPageVo> queryindexPageAll(IndexPageDTO param);

	public IndexPageVo queryindexPageByCondition(IndexPageDTO param);
	
}

