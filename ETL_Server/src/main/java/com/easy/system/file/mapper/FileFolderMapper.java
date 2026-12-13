package com.easy.system.file.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.file.dto.FileFolderDTO;
import com.easy.system.file.entity.FileFolder;
import com.easy.system.file.vo.FileFolderVo;

/**
 * 文件夹-接口
 * @author 
 * @time 
 */
@Mapper
public interface FileFolderMapper extends MapperDao<FileFolder> {
	
	@DataPermission(tableName ="TD_FILE_FOLDER",tableAlias = "D" )
	List<FileFolderVo> queryFileFolderPage(IPage<FileFolderVo> page,@Param("param")FileFolderDTO  param);

	@DataPermission(tableName ="TD_FILE_FOLDER",tableAlias = "D" )
	List<FileFolderVo> queryFileFolderAll(@Param("param")FileFolderDTO  param);

	@DataPermission(tableName ="TD_FILE_FOLDER",tableAlias = "D" )
	FileFolderVo queryFileFolderByCondition(@Param("param")FileFolderDTO  param);
	
}

