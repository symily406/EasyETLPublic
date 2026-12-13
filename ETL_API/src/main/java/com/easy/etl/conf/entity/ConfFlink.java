package com.easy.etl.conf.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.common.conf.Flink;

/**
 * FLINK配置-实体类
 * @table TD_CONF_FLINK
 * @author 邵勇
 * @time 2025-10-08
 */
@TableName(value = "TD_CONF_FLINK", autoResultMap = true)
public class ConfFlink extends Flink {
	public ConfFlink(){
		super();
	}
}

