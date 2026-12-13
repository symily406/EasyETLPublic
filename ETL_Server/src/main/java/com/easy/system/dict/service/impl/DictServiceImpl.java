package com.easy.system.dict.service.impl;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.spring.boot.ext.kit.sql.SqlKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.easy.system.dict.dto.DictDTO;
import com.easy.system.dict.entity.Dict;
import com.easy.system.dict.mapper.DictMapper;
import com.easy.system.dict.service.IDictService;
import com.easy.system.dict.vo.DictVo;

/**
 * 字典主表-服务类
 * @author
 * @time
 */
@Service
public class DictServiceImpl extends BaseServiceImpl<DictMapper, Dict> implements IDictService {

	@Override
	public Dict queryDictByCode(String dictCode) {
		Dict dictVo=baseMapper.getOne(new LambdaQueryWrapper<Dict>().eq(Dict::getDictCode, dictCode));
		return dictVo;
	}

	@Override
	public boolean saveOrUpdateDict(Dict dict) {
		return saveOrUpdate(dict);
	}

	@Override
	public IPage<DictVo> queryDictPage(IPage<DictVo> page, DictDTO param) {
		return page.setRecords(baseMapper.queryDictPage(page, param));
	}

	@Override
	public List<DictVo> queryDictAll(DictDTO param) {
		return baseMapper.queryDictAll(param);
	}

	@Override
	public DictVo queryDictByCondition(DictDTO param) {
		return baseMapper.queryDictByCondition(param);
	}
}

