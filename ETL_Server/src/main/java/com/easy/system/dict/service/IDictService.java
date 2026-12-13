package com.easy.system.dict.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.dict.dto.DictDTO;
import com.easy.system.dict.entity.Dict;
import com.easy.system.dict.vo.DictVo;

/**
 * 字典主表-服务类
 * @author 
 * @time 
 */
public interface  IDictService extends IBaseService<Dict> {
	
	public Dict queryDictByCode(String dictCode);

	public boolean saveOrUpdateDict(Dict dict);

	IPage<DictVo> queryDictPage(IPage<DictVo> page,DictDTO param);

	List<DictVo> queryDictAll(DictDTO param);

	public DictVo queryDictByCondition(DictDTO param);
	
}

