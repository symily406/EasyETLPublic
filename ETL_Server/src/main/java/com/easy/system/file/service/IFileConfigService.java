package com.easy.system.file.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.file.dto.FileConfigDTO;
import com.easy.system.file.entity.FileConfig;
import com.easy.system.file.vo.FileConfigVo;

/**
 * 文件上传配置-服务类
 * @author 
 * @time 
 */
public interface  IFileConfigService extends IBaseService<FileConfig> {

	public boolean saveOrUpdateFileConfig(FileConfig fileConfig);

	IPage<FileConfigVo> queryFileConfigPage(IPage<FileConfigVo> page,FileConfigDTO param);

	List<FileConfigVo> queryFileConfigAll(FileConfigDTO param);
	
	String queryFileAccept(FileConfigDTO param);

	public FileConfigVo queryFileConfigByCondition(FileConfigDTO param);
	
}

