package com.easy.system.company.service;

import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.company.entity.CompanyInfo;

/**
 * 企业简介-服务类
 * @author 
 * @time 
 */
public interface  ICompanyInfoService extends IBaseService<CompanyInfo> {

	public boolean saveOrUpdateCompanyInfo(CompanyInfo companyInfo);

}

