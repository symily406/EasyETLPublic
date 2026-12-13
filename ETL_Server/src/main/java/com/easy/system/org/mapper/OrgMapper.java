package com.easy.system.org.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.easy.system.org.dto.OrgDTO;
import com.easy.system.org.entity.Org;
import com.easy.system.org.vo.OrgVo;

/**
 * 机构-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface OrgMapper extends MapperDao<Org> {

	List<OrgVo> queryOrgPage(IPage<OrgVo> page, @Param("param") OrgDTO param);

	List<OrgVo> queryOrgAll(@Param("param") OrgDTO param);

	OrgVo queryOrgByCondition(@Param("param") OrgDTO param);
	
}

