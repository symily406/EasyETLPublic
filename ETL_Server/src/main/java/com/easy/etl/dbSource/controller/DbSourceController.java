package com.easy.etl.dbSource.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.common.db.em.DbEnum;
import com.easy.etl.common.db.kit.*;
import com.easy.etl.common.db.model.CatalogInfo;
import com.easy.etl.common.db.model.ColumnInfo;
import com.easy.etl.common.db.model.SchemaInfo;
import com.easy.etl.common.db.model.TableInfo;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.datax.model.Connection;
import com.easy.etl.dbSource.dto.DbSourceDTO;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.entity.DbSourceOpsAction;
import com.easy.etl.dbSource.service.IDbSourceOpsActionService;
import com.easy.etl.dbSource.service.IDbSourceService;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.dbSourceType.entity.DbSourceType;
import com.easy.etl.dbSourceType.service.IDbSourceTypeService;
import com.easy.run.cache.CacheManagement;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.cache.CacheKit;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import com.spring.boot.ext.plugin.mybatis.page.Condition;
import com.spring.boot.ext.plugin.mybatis.page.Query;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;

import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

/**
 * 数据源-控制器
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/dbSource")
public class DbSourceController extends BaseController {

    @Autowired
    private IDbSourceService dbSourceService;

    @Autowired
    private IDbSourceTypeService dbSourceTypeService;

    @Autowired
    private IDbSourceOpsActionService dbSourceOpsActionService;

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-获取数据源中的表")
    @GetMapping(value = "/queryDbSourcesColumns")
    public ApiResult<List<ColumnInfo>> queryDbSourcesColumns(@NotNull(message = "数据源不能为空") String dbSourceId, String tableName) {
        DbSourceVo dbSource = dbSourceService.getDbSourceById(dbSourceId);
        if (dbSource == null) {
            return ApiResult.fail("数据源错误");
        }
        if (StringUtils.isEmpty(tableName)) {
            return ApiResult.fail("请选择表");
        }

        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbCatalog(dbSource.getDbCatalog());
        try {
            DbEnum dbEnum = DbEnum.getBySourceTypeCode(dbSource.getSourceTypeCode());
            List<ColumnInfo> columns = new ArrayList<>();
            switch (dbEnum) {
                case ICEBERG_REST -> {
                    columns = DbIceberg.getTableColumns(
                            info.getDbKey(),
                            dbSource.getIcebergUrl(),
                            dbSource.getWarehouse(),
                            dbSource.getS3Endpoint(),
                            dbSource.getS3Accesskeyid(),
                            dbSource.getS3Secretaccesskey(),
                            dbSource.getS3Region(),
                            dbSource.getDbSchema(),
                            tableName
                    );
                }
                default -> {
                    columns = DbFactory.getTableColumns(info, dbSource.getDbCatalog(), dbSource.getDbSchema(), tableName);
                }
            }
            if (columns != null && !columns.isEmpty() && dbEnum != DbEnum.ICEBERG_REST) {
                List<String> primaryKeys = DbFactory.getPrimaryKeys(info, dbSource.getDbCatalog(), dbSource.getDbSchema(), tableName);
                outerLoop:
                for (ColumnInfo col : columns) {
                    for (String key : primaryKeys) {
                        if (StringUtils.equals(col.getColumnName(), key)) {
                            col.setIsPrimaryKey(1);
                            break outerLoop;
                        }
                    }
                }
            }
            return ApiResult.ok(columns);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ApiResult.fail("数据源连接失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-获取数据源中的表")
    @GetMapping(value = "/queryDbSourcesTables")
    public ApiResult<List<TableInfo>> queryDbSourcesTables(@NotNull(message = "数据源不能为空") String dbSourceId) {
        DbSourceVo dbSource = dbSourceService.getDbSourceById(dbSourceId);
        if (dbSource == null) {
            return ApiResult.fail("数据源错误");
        }

        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbCatalog(dbSource.getDbCatalog());

        try {
            List<TableInfo> tableInfos = new ArrayList<>();
            switch (DbEnum.getBySourceTypeCode(info.getSourceTypeCode())) {
                case ICEBERG_REST -> {
                    tableInfos = DbIceberg.getDbSourcesTables(
                            dbSource.getDbKey(),
                            dbSource.getIcebergUrl(),
                            dbSource.getWarehouse(),
                            dbSource.getS3Endpoint(),
                            dbSource.getS3Accesskeyid(),
                            dbSource.getS3Secretaccesskey(),
                            dbSource.getS3Region(),
                            dbSource.getDbSchema()
                    );
                }
                default -> {
                    tableInfos = DbFactory.getDbSourcesTables(info, dbSource.getDbCatalog(), dbSource.getDbSchema());
                }
            }
            for(TableInfo tableInfo : tableInfos){

            }
            return ApiResult.ok(tableInfos);
        } catch (Exception e) {
            DbFactory.removeDataSource(info);
            e.printStackTrace();
        }
        return ApiResult.fail("数据源连接失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-获取数据源中Catalog")
    @PostMapping(value = "/queryDbSourcesDbCatalog")
    public ApiResult<List<CatalogInfo>> queryDbSourcesDbCatalog(DbSourceDTO dbSourceDTO) {
        if (dbSourceDTO.getIsAccount() == 1 && StringUtils.isBlank(dbSourceDTO.getUserName())) {
            return ApiResult.fail("数据源连接失败");
        }
        if (dbSourceDTO.getIsPassword() == 1 && StringUtils.isBlank(dbSourceDTO.getPassword())) {
            return ApiResult.fail("数据源连接失败");
        }
        if (StringUtils.isNotBlank(dbSourceDTO.getJdbcUrl())
                && StringUtils.isNotBlank(dbSourceDTO.getJdbcDrive())
        ) {
            try {
                List<CatalogInfo> catalogs = DbFactory.getDbCatalog(dbSourceDTO.getJdbcUrl(), dbSourceDTO.getJdbcDrive(), dbSourceDTO.getUserName(), dbSourceDTO.getPassword());
                return ApiResult.ok(catalogs);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return ApiResult.fail("数据源连接失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-获取数据源中Schema")
    @PostMapping(value = "/queryDbSourcesDbSchema")
    public ApiResult<List<SchemaInfo>> queryDbSourcesDbSchema(DbSourceDTO dbSourceDTO) throws Exception {
        if (dbSourceDTO.getIsAccount() == 1 && StringUtils.isBlank(dbSourceDTO.getUserName())) {
            return ApiResult.fail("数据源连接失败");
        }
        if (dbSourceDTO.getIsPassword() == 1 && StringUtils.isBlank(dbSourceDTO.getPassword())) {
            return ApiResult.fail("数据源连接失败");
        }
        if (StringUtils.isBlank(dbSourceDTO.getJdbcUrl()) || StringUtils.isBlank(dbSourceDTO.getJdbcDrive())) {
            return ApiResult.fail("数据源连接失败");
        }
        DbSourceType dbSourceType = dbSourceTypeService.getById(dbSourceDTO.getSourceTypeId());
        List<SchemaInfo> schemas = new ArrayList<>();
        switch (DbEnum.getBySourceTypeCode(dbSourceType.getSourceTypeCode())) {
            case ICEBERG_REST:
                if (StringUtils.isBlank(dbSourceDTO.getIcebergUrl())) {
                    return ApiResult.fail("请输入iceberg.uri");
                }
                if (StringUtils.isBlank(dbSourceDTO.getWarehouse())) {
                    return ApiResult.fail("请输入warehouse");
                }
                if (StringUtils.isBlank(dbSourceDTO.getS3Endpoint())) {
                    return ApiResult.fail("请输入s3Endpoint");
                }
                if (StringUtils.isBlank(dbSourceDTO.getS3Accesskeyid())) {
                    return ApiResult.fail("请输入s3Accesskeyid");
                }
                if (StringUtils.isBlank(dbSourceDTO.getS3Secretaccesskey())) {
                    return ApiResult.fail("请输入s3Secretaccesskey");
                }
                if (StringUtils.isBlank(dbSourceDTO.getS3Region())) {
                    return ApiResult.fail("请输入s3.region");
                }
                String key = DbIceberg.getKey(dbSourceDTO.getIcebergUrl(), dbSourceDTO.getWarehouse(), dbSourceDTO.getS3Endpoint());
                schemas = DbIceberg.getDbSchemas(
                        key,
                        dbSourceDTO.getIcebergUrl(),
                        dbSourceDTO.getWarehouse(),
                        dbSourceDTO.getS3Endpoint(),
                        dbSourceDTO.getS3Accesskeyid(),
                        dbSourceDTO.getS3Secretaccesskey(),
                        dbSourceDTO.getS3Region()
                );
                DbIceberg.clear(key);
                break;
            default:
                try {
                    schemas = DbFactory.getDbSchemas(dbSourceDTO.getJdbcUrl(), dbSourceDTO.getJdbcDrive(), dbSourceDTO.getUserName(), dbSourceDTO.getPassword(), dbSourceDTO.getDbCatalog());
                } catch (Exception e) {
                    e.printStackTrace();
                }
        }
        return ApiResult.ok(schemas);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-测试据源")
    @PostMapping(value = "/testConnect")
    @SaCheckPermission(value = {"admin:etl:dbSource:test:connect"})
    public ApiResult testConnect(@Validated DbSourceVo dbSource) throws Exception {
        DbSourceType dbSourceType = dbSourceTypeService.getById(dbSource.getSourceTypeId());
        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbCatalog(dbSource.getDbCatalog());
        info.setSourceTypeCode(dbSourceType.getSourceTypeCode());
        DbConnectInfo connInfo = DbFactory.isConnection(info);
        return ApiResult.ok(connInfo);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-验证数据源连接")
    @GetMapping(value = "/validateConnect")
    public ApiResult validateConnect(@NotNull(message = "数据源ID不能为空") String dbSourceId) throws Exception {
        DbSourceVo dbSource = dbSourceService.getDbSourceById(dbSourceId);
        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbCatalog(dbSource.getDbCatalog());
        info.setSourceTypeCode(dbSource.getSourceTypeCode());
        DbConnectInfo connInfo = DbFactory.isConnection(info);
        if (!connInfo.isConnect()) {
            DbFactory.destroyDataSource(info);
            return ApiResult.fail("数据源:" + dbSource.getDbSourceName() + "连接失败!");
        }
        return ApiResult.ok(connInfo);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-重连")
    @GetMapping(value = "/reconnect")
    public ApiResult reconnect(@NotNull(message = "数据源ID不能为空") String dbSourceId) {
        DbSource dbSource = dbSourceService.getById(dbSourceId);
        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        try {
            DataSource ds = DbFactory.getDruidSource(info);
            DbConnectInfo connInfo = DbFactory.isConnection(ds);
            info.setDbSchema(dbSource.getDbSchema());
            info.setDbCatalog(dbSource.getDbCatalog());
            if (!connInfo.isConnect()) {
                DbFactory.destroyDataSource(info);
                return ApiResult.fail("数据源:" + dbSource.getDbSourceName() + "连接失败!");
            }
            return ApiResult.fail("数据源连接成功");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ApiResult.fail("数据源连接失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "表路径-Hive有效")
    @GetMapping(value = "/hiveTablePath")
    public ApiResult tablePath(@NotNull(message = "数据源ID不能为空") String dbSourceId, @NotNull(message = "表名不能为空") String tableName) {
        DbSourceVo dbSource = dbSourceService.getDbSourceById(dbSourceId);
        if (ObjectUtils.isEmpty(dbSource)) {
            return ApiResult.fail("数据源不存在");
        }
        String tablePath = "";
        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbDialect(dbSource.getDbDialect());
        switch (DbEnum.getBySourceTypeCode(dbSource.getSourceTypeCode())) {
            case HIVE:
            case SPARK:
                tablePath = HiveKit.hiveTablePath(info, tableName);
                break;
            default:
        }
        return ApiResult.ok(tablePath);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-保存或修改")
    @PostMapping(value = "/saveOrUpdate")
    @SaCheckPermission(value = {"admin:etl:sourceType:dbSource:add", "admin:etl:sourceType:dbSource:edit"})
    public ApiResult saveOrUpdate(@Validated DbSourceDTO dbSource) throws Exception {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
        }
        DbSourceType dbSourceType = dbSourceTypeService.getById(dbSource.getSourceTypeId());
        DbInfo info = new DbInfo();
        BeanUtil.copyProperties(dbSource, info, true);
        info.setDbSchema(dbSource.getDbSchema());
        info.setDbCatalog(dbSource.getDbCatalog());
        info.setSourceTypeCode(dbSourceType.getSourceTypeCode());
        DbConnectInfo connInfo = DbFactory.isConnection(info);
        if (!connInfo.isConnect()) {
            return ApiResult.fail(connInfo.getMessage());
        }
        dbSource.setIsConn(1);

        DbSourceOpsAction dbSourceOpsAction = JsonKit.parseObject(dbSource.getDbSourceOpsAction(), DbSourceOpsAction.class);
        if (dbSourceService.saveOrUpdateDbSource(dbSource, dbSourceOpsAction)) {
            DbFactory.destroyDataSource(info);
            return ApiResult.ok(dbSource);
        }
        return ApiResult.fail("更新失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-根据主键表维护操作")
    @GetMapping(value = "/getSourceOpsActionById")
    @SaCheckPermission(value = {"admin:etl:sourceType:dbSource:add", "admin:etl:sourceType:dbSource:edit"})
    public ApiResult<DbSourceOpsAction> getSourceOpsActionById(@NotNull(message = "主键不能为空") String dbSourceId) {
        DbSourceOpsAction dbSourceOpsAction=dbSourceOpsActionService.getDbSourceOpsActionById(dbSourceId);
        if (ObjectUtils.isEmpty(dbSourceOpsAction)){
            dbSourceOpsAction=new DbSourceOpsAction();
            dbSourceOpsAction.setMetadataEnabled(0);
            dbSourceOpsAction.setRewriteDataFilesEnabled(0);
            dbSourceOpsAction.setExpireSnapshotsEnabled(0);
            dbSourceOpsAction.setExpireSnapshotsRetainLast(10);
            dbSourceOpsAction.setExpireSnapshotsMethod(1);
            dbSourceOpsAction.setRemoveOrphanFilesEnabled(0);
            dbSourceOpsAction.setRemoveOrphanFilesOlderHours(24);
            dbSourceOpsAction.setRewriteManifestsEnabled(0);
        }
        return ApiResult.ok(dbSourceOpsAction);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-分页查询")
    @GetMapping(value = "/queryPage")
    @SaCheckPermission(value = {"admin:etl:sourceType:dbSource:queryPage"})
    public ApiResult<IPage<DbSourceVo>> queryPage(Query query, DbSourceDTO param) {
        IPage<DbSourceVo> page = dbSourceService.queryDbSourcePage(Condition.getPage(query), param);
        for (DbSourceVo vo:page.getRecords()) {
            vo.setPassword(null);
        }
        return ApiResult.ok(page);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-根据主键返回")
    @GetMapping(value = "/getById")
    @SaCheckPermission(value = {"admin:etl:sourceType:dbSource:getById"})
    public ApiResult<DbSourceVo> getById(@NotNull(message = "主键不能为空") String dbSourceId) {
        return ApiResult.ok(dbSourceService.getDbSourceById(dbSourceId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源-根据主键删除")
    @GetMapping(value = "/deleteById")
    @SaCheckPermission(value = {"admin:etl:sourceType:dbSource:deleteById"})
    public ApiResult deleteById(@NotNull(message = "主键不能为空") String dbSourceId) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行删除操作!!");
        }
        dbSourceService.deleteDbSourceById(dbSourceId);
        return ApiResult.ok();
    }

}

