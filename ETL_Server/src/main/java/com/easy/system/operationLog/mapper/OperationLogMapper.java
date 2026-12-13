package com.easy.system.operationLog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import com.spring.boot.permissions.annotation.DataPermission;
import com.easy.system.operationLog.dto.OperationLogDTO;
import com.easy.system.operationLog.entity.OperationLog;
import com.easy.system.operationLog.vo.OperationLogVo;

/**
 * 操作日志-接口
 * 
 * @author
 * @time
 */
@Mapper
public interface OperationLogMapper extends MapperDao<OperationLog> {

	@DataPermission(tableName ="TH_OPERATION_LOG",tableAlias = "D" )
	List<OperationLogVo> queryOperationLogPage(IPage<OperationLogVo> page, @Param("param") OperationLogDTO param);

	@DataPermission(tableName ="TH_OPERATION_LOG",tableAlias = "D" )
	List<OperationLogVo> queryOperationLogAll(@Param("param") OperationLogDTO param);

	@DataPermission(tableName ="TH_OPERATION_LOG",tableAlias = "D" )
	OperationLogVo queryOperationLogByCondition(@Param("param") OperationLogDTO param);
	
}

