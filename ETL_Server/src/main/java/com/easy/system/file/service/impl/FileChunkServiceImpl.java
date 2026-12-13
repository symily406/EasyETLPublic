package com.easy.system.file.service.impl;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.spring.boot.ext.kit.PathKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.easy.etl.core.init.Config;
import com.easy.system.file.dto.FileChunkDTO;
import com.easy.system.file.entity.FileChunk;
import com.easy.system.file.mapper.FileChunkMapper;
import com.easy.system.file.service.IFileChunkService;
import com.easy.system.file.vo.FileChunkVo;

import cn.hutool.core.io.FileUtil;

/**
 * 文件上传分片-服务类
 * 
 * @author
 * @time
 */
@Service
public class FileChunkServiceImpl extends BaseServiceImpl<FileChunkMapper, FileChunk> implements IFileChunkService {

	@Override
	public boolean saveOrUpdateFileChunk(FileChunk fileChunk) {
		return saveOrUpdate(fileChunk);
	}

	@Override
	public List<FileChunkVo> queryFileChunkAll(String identifier) {
		FileChunkDTO param = new FileChunkDTO();
		param.setIdentifier(identifier);
		return baseMapper.queryFileChunkAll(param);
	}

	@Override
	public boolean fileRemoved(String identifier) {
		FileChunk fileChunk = this
				.getOne(new QueryWrapper<FileChunk>().lambda().eq(FileChunk::getIdentifier, identifier), false);
		if (fileChunk != null) {
			File saveFolder = FileUtil
					.mkdir(PathKit.handle(Config.chunkPath.concat("/").concat(fileChunk.getIdentifier())));
			FileUtil.del(saveFolder);

			baseMapper.deleteAbsoluteWrapper(
					new LambdaQueryWrapper<FileChunk>().eq(FileChunk::getIdentifier, identifier));
			return true;
		}
		return false;
	}

	@Override
	public boolean updateChunkParentId(String identifier, String parentId) {
		baseMapper.update(new LambdaUpdateWrapper<FileChunk>().eq(FileChunk::getIdentifier, identifier)
				.set(FileChunk::getParentId, parentId));
		return true;
	}

	@Override
	public boolean deleteFileChunkById(FileChunk fileChunk) {
		FileUtil.del(FileUtil.file(fileChunk.getSavePath()).getParent());
		baseMapper.deleteAbsoluteWrapper(
					new LambdaQueryWrapper<FileChunk>()
					.eq(FileChunk::getIdentifier, fileChunk.getIdentifier())
				);
		return true;
	}

}

