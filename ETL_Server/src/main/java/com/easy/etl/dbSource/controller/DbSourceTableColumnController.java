package com.easy.etl.dbSource.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.dbSource.dto.DbSourceTableColumnDTO;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import com.easy.etl.dbSource.service.IDbSourceTableColumnService;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.page.Condition;
import com.spring.boot.ext.plugin.mybatis.page.Query;

import java.util.List;

/**
 * 数据源表字段-控制器
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/dbSourceTableColumn")
public class DbSourceTableColumnController extends BaseController {

    @Autowired
    private IDbSourceTableColumnService dbSourceTableColumnService;

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源表字段-保存或修改")
    @PostMapping(value = "/saveOrUpdate")
    @SaCheckPermission(value = {"admin:etl:dbSourceTableColumn:add", "admin:etl:dbSourceTableColumn:edit"})
    public ApiResult saveOrUpdate(@Validated DbSourceTableColumn dbSourceTableColumn) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
        }
        if (dbSourceTableColumnService.saveOrUpdateDbSourceTableColumn(dbSourceTableColumn)) {
            return ApiResult.ok(dbSourceTableColumn);
        }
        return ApiResult.fail("更新失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源表字段-分页查询")
    @GetMapping(value = "/queryDbSourceTableColumn")
    @SaCheckPermission(value = {"admin:etl:dbSourceTableColumn:queryDbSourceTableColumn"})
    public ApiResult queryDbSourceTableColumn(DbSourceTableColumnDTO param) {
        List<DbSourceTableColumn> page = dbSourceTableColumnService.queryDbSourceTableColumn(param);
        return ApiResult.ok(page);
    }

    @DebugAnnotation(desc = "数据源表字段-根据主键返回")
    @GetMapping(value = "/getById")
    @SaCheckPermission(value = {"admin:etl:dbSourceTableColumn:getById"})
    public ApiResult<DbSourceTableColumn> getById(@NotNull(message = "主键不能为空") String columnId) {
        return ApiResult.ok(dbSourceTableColumnService.getDbSourceTableColumnByTableId(columnId));
    }

}

