package com.easy.system.operationLog.service.impl;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import com.easy.system.operationLog.dto.OperationLogDTO;
import com.easy.system.operationLog.entity.OperationLog;
import com.easy.system.operationLog.entity.OperationLogInfo;
import com.easy.system.operationLog.mapper.OperationLogInfoMapper;
import com.easy.system.operationLog.mapper.OperationLogMapper;
import com.easy.system.operationLog.service.IOperationLogService;
import com.easy.system.operationLog.vo.OperationLogVo;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 操作日志-服务类
 * 
 * @author
 * @time
 */
@Service
public class OperationLogServiceImpl extends BaseServiceImpl<OperationLogMapper, OperationLog>
		implements IOperationLogService {
	@Autowired
	private OperationLogInfoMapper operationLogInfoMapper;

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean batchDelete(List<String> ids) {
		operationLogInfoMapper
				.deleteAbsoluteWrapper(new LambdaQueryWrapper<OperationLogInfo>().in(OperationLogInfo::getLogId, ids));
		baseMapper.deleteAbsoluteWrapper(new LambdaQueryWrapper<OperationLog>().eq(OperationLog::getLogId, ids)

		);
		return true;
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean saveOrUpdateOperationLog(HttpServletRequest request, MethodSignature methodSignature, String params,
			String result, int resultLength, Long runTimer) {
		
		String url = request.getRequestURL().toString();
		
		HttpSession session = request.getSession();
		String id = session.getId();
		String requestMethod = request.getMethod();
		String servletPath = request.getServletPath();

		Method method = methodSignature.getMethod();
		DebugAnnotation logAnnotation = method.getAnnotation(DebugAnnotation.class);
		if (logAnnotation != null) {
			String desc = logAnnotation.desc();
			String declaringClass = method.getDeclaringClass().getName();
			String controller = declaringClass.concat(".").concat(method.getName()).concat("()");
			OperationLog log = new OperationLog();
			log.setLogId(id);
			log.setName(desc);
			log.setMode(requestMethod);
			log.setUrl(url);
			log.setController(controller);
			log.setMethod(method.getName());
			log.setIp(resolveClientIp(request));
			log.setUsageTime(runTimer);
			if (logAnnotation.logType() == 0) {
				log.setOrgId(StpUtil.getExtra("orgId").toString());
				log.setCompanyId(StpUtil.getExtra("companyId").toString());
				log.setAddUserId(StpUtil.getExtra("staffId").toString());
			}
			log.setLogType(logAnnotation.logType());
			log.setEnable(1);
			saveOrUpdate(log);

			OperationLogInfo info = new OperationLogInfo();
			info.setLogId(id);
			if (resultLength != -1) {
				params = StringUtils.substring(params, 0, resultLength);
				result = StringUtils.substring(result, 0, resultLength);
			}
			info.setRequestInfo(params);
			info.setResponseInfo(result);
			operationLogInfoMapper.insert(info);
		}
		return true;
	}

	@Override
	public IPage<OperationLogVo> queryOperationLogPage(IPage<OperationLogVo> page, OperationLogDTO param) {
		return page.setRecords(baseMapper.queryOperationLogPage(page, param));
	}

	@Override
	public List<OperationLogVo> queryOperationLogAll(OperationLogDTO param) {
		return baseMapper.queryOperationLogAll(param);
	}

	@Override
	public OperationLogVo queryOperationLogByCondition(OperationLogDTO param) {
		return baseMapper.queryOperationLogByCondition(param);
	}

	private String resolveClientIp(HttpServletRequest request) {
		if (request == null) {
			return null;
		}
		String[] headers = { "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP" };
		for (String header : headers) {
			String value = request.getHeader(header);
			if (StringUtils.isBlank(value) || "unknown".equalsIgnoreCase(value)) {
				continue;
			}
			
			int comma = value.indexOf(',');
			String ip = (comma > 0 ? value.substring(0, comma) : value).trim();
			if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
				return ip;
			}
		}
		return request.getRemoteAddr();
	}

}

