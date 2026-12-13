package com.easy.etl.conf.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.common.conf.Store;

/**
 * 存储配置-实体类
 * @table TD_CONF_STORE
 * @author 邵勇
 * @time 2025-10-08
 */
@TableName(value = "TD_CONF_STORE", autoResultMap = true)
public class ConfStore extends Store {
	public ConfStore(){
		super();
	}
}

