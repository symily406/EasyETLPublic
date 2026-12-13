package com.easy.system.dict.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.dict.dto.DictValuesDTO;
import com.easy.system.dict.entity.DictValues;
import com.easy.system.dict.vo.DictValuesVo;

/**
 * 字典值-服务类
 * @author 
 * @time 
 */
public interface  IDictValuesService extends IBaseService<DictValues> {

	public boolean saveOrUpdateDictValues(DictValues dictValues);

	IPage<DictValuesVo> queryDictValuesPage(IPage<DictValuesVo> page,DictValuesDTO param);

	List<DictValuesVo> queryDictValuesAll(DictValuesDTO param);

	public DictValuesVo queryDictValuesByCondition(DictValuesDTO param);
	
}

