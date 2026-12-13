package com.easy.etl.projectMember.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.projectMember.dto.ProjectMemberDTO;
import com.easy.etl.projectMember.entity.ProjectMember;
import com.easy.etl.projectMember.vo.ProjectMemberVo;
import com.easy.etl.projectMember.vo.ProjectMemberWorkSpaceVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

import java.util.List;

/**
 * 项目成员-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IProjectMemberService extends IBaseService<ProjectMember> {

	public List<ProjectMemberWorkSpaceVo> queryProjectMemberWorkSpace(ProjectMemberDTO param);

	public boolean saveOrUpdateProjectMember(ProjectMember projectMember,String memberArrs);

	IPage<ProjectMemberVo> queryProjectMemberPage(IPage<ProjectMemberVo> page, ProjectMemberDTO param);

}

