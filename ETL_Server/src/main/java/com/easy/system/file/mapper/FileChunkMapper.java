package com.easy.system.file.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.file.dto.FileChunkDTO;
import com.easy.system.file.entity.FileChunk;
import com.easy.system.file.vo.FileChunkVo;

/**
 * 文件上传分片-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface FileChunkMapper extends MapperDao<FileChunk> {

	@DataPermission(tableName = "TM_FILE_CHUNK", tableAlias = "D")
	List<FileChunkVo> queryFileChunkAll(@Param("param") FileChunkDTO param);
	
}

