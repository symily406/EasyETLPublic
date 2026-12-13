package com.easy.etl.dbSource.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.common.db.kit.DbIceberg;
import com.easy.etl.dbSource.dto.DbSourceDTO;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.easy.etl.dbSource.mapper.DbSourceMapper;
import com.easy.etl.dbSource.mapper.DbSourceOpsActionMapper;
import com.easy.etl.dbSource.service.IDbSourceService;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.dbSourceType.entity.DbSourceType;
import com.easy.etl.utils.CronCalculator;
import com.github.yulichang.query.MPJLambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据源-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Service
public class DbSourceServiceImpl extends BaseServiceImpl<DbSourceMapper, DbSource> implements IDbSourceService {

    @Autowired
    private DbSourceOpsActionMapper dbSourceOpsActionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateDbSource(DbSource dbSource, DbSourceOpsAction dbSourceOpsAction) {
        if (ObjectUtils.isEmpty(dbSource.getDbSourceId())) {
            dbSource.setDbSourceId(idBulider());
        }
        DbSourceVo dbSourceVo = new DbSourceVo();
        BeanUtils.copyProperties(dbSource, dbSourceVo);
        DbIceberg.clear(dbSourceVo.getDbKey());
        saveOrUpdate(dbSource);
        dbSourceOpsAction.setDbSourceId(dbSource.getDbSourceId());
        dbSourceOpsAction.setOpsActionId(dbSource.getDbSourceId());
        if (dbSourceOpsAction.getMetadataEnabled() == 1) {
            dbSourceOpsAction.setMetadataNextExecuteTime(DateUtil.toLocalDateTime(CronCalculator.calculator(dbSourceOpsAction.getMetadataCron())));
        }
        if (dbSourceOpsAction.getMaintenanceEnabled() == 1) {
            dbSourceOpsAction.setMaintenanceNextExecuteTime(DateUtil.toLocalDateTime(CronCalculator.calculator(dbSourceOpsAction.getMaintenanceCron())));
        }
        dbSourceOpsActionMapper.insertOrUpdate(dbSourceOpsAction);
        return true;
    }

    @Override
    public IPage<DbSourceVo> queryDbSourcePage(IPage<DbSourceVo> page, DbSourceDTO param) {
        return page.setRecords(baseMapper.queryDbSourcePage(page, param));
    }

    @Override
    public List<DbSourceVo> queryDbSourceAll(DbSourceDTO param) {
        return baseMapper.queryDbSourceAll(param);
    }

    @Override
    public DbSourceVo queryDbSourceByCondition(DbSourceDTO param) {
        return baseMapper.queryDbSourceByCondition(param);
    }

    @Override
    public DbSourceVo getDbSourceById(String dbSourceId) {
        DbSourceVo dbSourceVo = baseMapper.getDbSourceById(dbSourceId);
        if (!ObjectUtils.isEmpty(dbSourceVo)) {
            dbSourceVo.setDbSourceOpsAction(dbSourceOpsActionMapper.selectById(dbSourceId));
        }
        return dbSourceVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDbSourceById(String dbSourceId) {
        baseMapper.deleteById(dbSourceId);
        dbSourceOpsActionMapper.deleteById(dbSourceId);
    }
}

