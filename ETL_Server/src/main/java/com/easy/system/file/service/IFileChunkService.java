package com.easy.system.file.service;

import java.util.List;

import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.file.entity.FileChunk;
import com.easy.system.file.vo.FileChunkVo;

/**
 * 文件上传分片-服务类
 * @author 
 * @time 
 */
public interface  IFileChunkService extends IBaseService<FileChunk> {
	
	public boolean deleteFileChunkById(FileChunk fileChunk);
	
	public boolean updateChunkParentId(String identifier,String parentId);

	public boolean saveOrUpdateFileChunk(FileChunk fileChunk);

	List<FileChunkVo> queryFileChunkAll(String identifier);
	
	boolean fileRemoved(String identifier);

}

