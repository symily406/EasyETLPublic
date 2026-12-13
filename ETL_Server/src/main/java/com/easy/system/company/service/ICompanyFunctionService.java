package com.easy.system.company.service;

import java.util.List;

import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.company.dto.CompanyFunctionDTO;
import com.easy.system.company.entity.CompanyFunction;
import com.easy.system.company.vo.CompanyFunctionVo;

/**
 * 企业功能-服务类
 * @author 
 * @time 
 */
public interface  ICompanyFunctionService extends IBaseService<CompanyFunction> {

	List<CompanyFunctionVo> queryCompanyFunctionAll(CompanyFunctionDTO param);

}

