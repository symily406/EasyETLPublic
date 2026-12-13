package com.easy.etl.conf.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.common.conf.General;

/**
 * 通用执行器配置-实体类
 *
 * @author 邵勇
 * @table TD_CONF_GENERAL
 * @time 2025-10-08
 */
@TableName(value = "TD_CONF_GENERAL", autoResultMap = true)
public class ConfGeneral extends General {
    public ConfGeneral() {
        super();
    }
}

