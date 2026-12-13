package com.easy.system.indexPage.service.impl;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.easy.system.indexPage.dto.IndexPageDTO;
import com.easy.system.indexPage.entity.IndexPage;
import com.easy.system.indexPage.mapper.IndexPageMapper;
import com.easy.system.indexPage.service.IIndexPageService;
import com.easy.system.indexPage.vo.IndexPageVo;

/**
 * 系统首页-服务类
 * @author 
 * @time 
 */
@Service
public class IndexPageServiceImpl extends BaseServiceImpl<IndexPageMapper, IndexPage> implements IIndexPageService {

	@Override
	public boolean saveOrUpdateindexPage(IndexPage systemIndexPage) {
		return saveOrUpdate(systemIndexPage);
	}

	@Override
	public IPage<IndexPageVo> queryindexPagePage(IPage<IndexPageVo> page, IndexPageDTO param) {
		return page.setRecords(baseMapper.queryindexPagePage(page, param));
	}

	@Override
	public List<IndexPageVo> queryindexPageAll(IndexPageDTO param) {
		return baseMapper.queryindexPageAll(param);
	}

	@Override
	public IndexPageVo queryindexPageByCondition(IndexPageDTO param) {
		return baseMapper.queryindexPageByCondition(param);
	}
}

