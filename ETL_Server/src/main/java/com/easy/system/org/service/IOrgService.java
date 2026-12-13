package com.easy.system.org.service;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.company.dto.CompanyDTO;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.org.entity.Org;
import com.easy.system.org.vo.OrgDropDownVo;
import com.easy.system.org.vo.OrgTreeVo;
import com.easy.system.org.vo.OrgVo;

/**
 * 机构-服务类
 * @author 
 * @time 
 */
public interface  IOrgService extends IBaseService<Org> {
	
	List<OrgDropDownVo> queryOrgDropDown(OrgDTO  param);

	public boolean saveOrUpdateOrg(Org org);

	IPage<OrgVo> queryOrgPage(IPage<OrgVo> page,OrgDTO param);

	List<OrgTreeVo> queryOrgAll(CompanyDTO companyDTO,OrgDTO param);

	public OrgVo queryOrgByCondition(OrgDTO param);
	
}

