package com.easy.system.company.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.company.entity.Company;
import com.easy.system.company.vo.CompanyVo;

/**
 * 企业-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface CompanyMapper extends MapperDao<Company> {
	
	List<CompanyVo> queryCompanyDropDown(@Param("param") CompanyDTO param);

	List<CompanyVo> queryCompanyPage(IPage<CompanyVo> page, @Param("param") CompanyDTO param);

	List<CompanyVo> queryCompanyAll(@Param("param") CompanyDTO param);

	CompanyVo queryCompanyByCondition(@Param("param") CompanyDTO param);
	
}

