package com.easy.etl.dbSource.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easy.etl.dbSource.dto.DbSourceTableColumnDTO;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 数据源表字段-接口
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface DbSourceTableColumnMapper extends MapperDao<DbSourceTableColumn> {
    
    default List<DbSourceTableColumn> queryDbSourceTableColumn(@Param("param") DbSourceTableColumnDTO param) {
        return this.selectList(
                new LambdaQueryWrapper<DbSourceTableColumn>()
                        .eq(StringUtils.isNotBlank(param.getTableId()), DbSourceTableColumn::getTableId, param.getTableId())
                        .eq(StringUtils.isNotBlank(param.getColumnName()), DbSourceTableColumn::getColumnName, param.getColumnName())
                        .eq(StringUtils.isNotBlank(param.getDbSourceId()), DbSourceTableColumn::getColumnType, param.getDbSourceId())
                        .orderByAsc(DbSourceTableColumn::getShowOrder)
        );
    }
}

