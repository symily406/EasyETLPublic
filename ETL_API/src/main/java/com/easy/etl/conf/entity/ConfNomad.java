package com.easy.etl.conf.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.common.conf.Nomad;

/**
 * HashiCorp Nomad配置-实体类
 *
 * @author 邵勇
 * @table TD_CONF_NOMAD
 * @time 2025-10-08
 */
@TableName(value = "TD_CONF_NOMAD", autoResultMap = true)
public class ConfNomad extends Nomad {
    public ConfNomad() {
        super();
    }
}

