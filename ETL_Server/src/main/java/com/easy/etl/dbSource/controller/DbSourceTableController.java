package com.easy.etl.dbSource.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.dbSource.dto.DbSourceTableDTO;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.easy.etl.dbSource.service.IDbSourceTableService;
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
 * 数据源表-控制器
 *
 * @author 邵勇
 * @time 2025-10-08
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/dbSourceTable")
public class DbSourceTableController extends BaseController {

    @Autowired
    private IDbSourceTableService dbSourceTableService;

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源表-保存或修改")
    @PostMapping(value = "/saveOrUpdate")
    @SaCheckPermission(value = {"admin:etl:dbSourceTable:add", "admin:etl:dbSourceTable:edit"})
    public ApiResult saveOrUpdate(@Validated DbSourceTable dbSourceTable) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
        }
        if (dbSourceTableService.saveOrUpdateDbSourceTable(dbSourceTable)) {
            return ApiResult.ok(dbSourceTable);
        }
        return ApiResult.fail("更新失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源表-分页查询")
    @GetMapping(value = "/queryDbSourceTables")
    @SaCheckPermission(value = {"admin:etl:dbSourceTable:queryDbSourceTables"})
    public ApiResult queryDbSourceTables(DbSourceTableDTO param) {
        List<DbSourceTable> list = dbSourceTableService.queryDbSourceTables(param);
        return ApiResult.ok(list);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "数据源表-根据主键返回")
    @GetMapping(value = "/getById")
    @SaCheckPermission(value = {"biz:bake:dbSourceTable:getById"})
    public ApiResult<DbSourceTable> getById(@NotNull(message = "主键不能为空") String tableId) {
        return ApiResult.ok(dbSourceTableService.queryDbSourceTableById(tableId));
    }

}

