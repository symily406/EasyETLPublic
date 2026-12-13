package com.easy.etl.dbSource.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easy.etl.dbSource.dto.DbSourceTableDTO;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.util.ObjectUtils;

import java.util.List;

/**
 * 数据源表-接口
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface DbSourceTableMapper extends MapperDao<DbSourceTable> {

    default List<DbSourceTable> queryDbSourceTables(@Param("param") DbSourceTableDTO param) {
        return selectList(
                new LambdaQueryWrapper<DbSourceTable>()
                        .eq(StringUtils.isNotBlank(param.getDbSourceId()), DbSourceTable::getDbSourceId, param.getDbSourceId())
                        .eq(StringUtils.isNotBlank(param.getTableName()), DbSourceTable::getTableName, param.getTableName())
                        .eq(StringUtils.isNotBlank(param.getTableComment()), DbSourceTable::getTableComment, param.getTableComment())
                        .in(!ObjectUtils.isEmpty(param.getDbSourceIds()),DbSourceTable::getDbSourceId, param.getDbSourceIds())
                        .orderByDesc(DbSourceTable::getShowOrder)
        );
    }

}

