package com.easy.system.file.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.file.dto.FileInfoDTO;
import com.easy.system.file.entity.FileInfo;
import com.easy.system.file.vo.FileInfoVo;

/**
 * 附件-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface FileInfoMapper extends MapperDao<FileInfo> {

	@DataPermission(tableName = "TD_FILE_INFO", tableAlias = "D")
	List<FileInfoVo> queryFileInfoPage(IPage<FileInfoVo> page, @Param("param") FileInfoDTO param);

	@DataPermission(tableName = "TD_FILE_INFO", tableAlias = "D")
	List<FileInfoVo> queryFileInfoAll(@Param("param") FileInfoDTO param);

	@DataPermission(tableName = "TD_FILE_INFO", tableAlias = "D")
	FileInfoVo queryFileInfoByCondition(@Param("param") FileInfoDTO param);
	
}

