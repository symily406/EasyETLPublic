package com.easy.system.file.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.file.dto.FileInfoDTO;
import com.easy.system.file.entity.FileInfo;
import com.easy.system.file.vo.FileInfoVo;
import com.easy.system.file.vo.UserResourcesVo;

/**
 * 附件-服务类
 * @author 
 * @time 
 */
public interface  IFileInfoService extends IBaseService<FileInfo> {
	
	public UserResourcesVo saveOrUpdateFileInfo(FileInfo fileInfo,String parentId,boolean speedPass);

	IPage<FileInfoVo> queryFileInfoPage(IPage<FileInfoVo> page,FileInfoDTO param);

	List<FileInfoVo> queryFileInfoAll(FileInfoDTO param);

	public FileInfoVo queryFileInfoByCondition(FileInfoDTO param);
	
}

