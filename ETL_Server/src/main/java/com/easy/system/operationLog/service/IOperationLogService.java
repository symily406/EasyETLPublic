package com.easy.system.operationLog.service;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.aspectj.lang.reflect.MethodSignature;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;
import com.easy.system.operationLog.dto.OperationLogDTO;
import com.easy.system.operationLog.entity.OperationLog;
import com.easy.system.operationLog.vo.OperationLogVo;

/**
 * 操作日志-服务类
 * 
 * @author
 * @time
 */
public interface IOperationLogService extends IBaseService<OperationLog> {
	
	public boolean batchDelete(List<String> ids);
	
	public boolean saveOrUpdateOperationLog(HttpServletRequest request, MethodSignature methodSignature, String params,String result,int resultLength,Long runTimer);

	IPage<OperationLogVo> queryOperationLogPage(IPage<OperationLogVo> page, OperationLogDTO param);

	List<OperationLogVo> queryOperationLogAll(OperationLogDTO param);

	public OperationLogVo queryOperationLogByCondition(OperationLogDTO param);
	
}

