package com.easy.etl.dbSource.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 数据源运维动作配置表-接口
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface DbSourceOpsActionMapper extends MapperDao<DbSourceOpsAction> {
    default List<DbSourceOpsAction> queryAll(LambdaQueryWrapper<DbSourceOpsAction> lambdaQueryWrapper) {
        return selectList(lambdaQueryWrapper);
    }
}

