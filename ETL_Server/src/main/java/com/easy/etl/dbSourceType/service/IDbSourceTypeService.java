package com.easy.etl.dbSourceType.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.dbSourceType.dto.DbSourceTypeDTO;
import com.easy.etl.dbSourceType.entity.DbSourceType;
import com.easy.etl.dbSourceType.vo.DbSourceTypeVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 数据源类型-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IDbSourceTypeService extends IBaseService<DbSourceType> {

    public boolean saveOrUpdateDbSourceType(DbSourceType dbSourceType);

    IPage<DbSourceTypeVo> queryDbSourceTypePage(IPage<DbSourceTypeVo> page, DbSourceTypeDTO param);

    List<DbSourceTypeVo> queryDbSourceTypeAll(DbSourceTypeDTO param);

    public DbSourceTypeVo queryDbSourceTypeByCondition(DbSourceTypeDTO param);
    
}

