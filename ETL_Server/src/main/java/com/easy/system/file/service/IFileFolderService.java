package com.easy.system.file.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.file.dto.FileConfigDTO;
import com.easy.system.file.dto.FileFolderDTO;
import com.easy.system.file.entity.FileFolder;
import com.easy.system.file.vo.FileFolderTreeVo;
import com.easy.system.file.vo.FileFolderVo;

/**
 * 文件夹-服务类
 * @author 
 * @time 
 */
public interface  IFileFolderService extends IBaseService<FileFolder> {
	
	public boolean deleteFolder(String folderId);
	
	public List<FileFolderTreeVo> folderTreeVos(FileConfigDTO fileConfigDTO,FileFolderDTO fileFolderDTO);

	public boolean saveOrUpdateFileFolder(FileFolder fileFolder);

	IPage<FileFolderVo> queryFileFolderPage(IPage<FileFolderVo> page,FileFolderDTO param);

	List<FileFolderVo> queryFileFolderAll(FileFolderDTO param);

	public FileFolderVo queryFileFolderByCondition(FileFolderDTO param);
	
}

