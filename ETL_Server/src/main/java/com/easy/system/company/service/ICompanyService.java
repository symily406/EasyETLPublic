package com.easy.system.company.service;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.company.dto.CompanyFunctionDTO;
import com.easy.system.company.dto.InitCompanyDTO;
import com.easy.system.company.entity.Company;
import com.easy.system.company.entity.CompanyInfo;
import com.easy.system.company.vo.CompanyVo;

/**
 * 企业-服务类
 * 
 * @author
 * @time
 */
public interface ICompanyService extends IBaseService<Company> {

	public boolean initCompany(InitCompanyDTO param);
	
	public List<CompanyVo> queryCompanyDropDown(CompanyDTO param);

	public boolean saveOrUpdateCompany(Company company, CompanyInfo info, List<CompanyFunctionDTO> menu);

	IPage<CompanyVo> queryCompanyPage(IPage<CompanyVo> page, CompanyDTO param);

	List<CompanyVo> queryCompanyAll(CompanyDTO param);

	public CompanyVo queryCompanyByCondition(CompanyDTO param);
	
}

