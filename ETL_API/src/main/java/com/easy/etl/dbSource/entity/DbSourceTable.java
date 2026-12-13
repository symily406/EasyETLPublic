package com.easy.etl.dbSource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.core.entity.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

/**
 * 数据源表-实体类
 *
 * @author 邵勇
 * @table TD_DB_SOURCE_TABLE
 * @time 2025-10-08
 */
@TableName(value = "TD_DB_SOURCE_TABLE", autoResultMap = true)
public class DbSourceTable extends BaseEntity {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "TABLE_ID", type = IdType.ASSIGN_ID)
    private String tableId;

    @TableField(value = "DB_SOURCE_ID")
    private String dbSourceId;
    
    @TableField(value = "TABLE_NAME")
    private String tableName;
    
    @TableField(value = "TABLE_COMMENT")
    private String tableComment;
    
    @TableField(value = "PLATFORM_TABLE_COMMENT")
    private String platformTableComment;
    
    @TableField(value = "IS_EFFECTIVE")
    private Integer isEffective;

    public DbSourceTable() {
        super();
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getDbSourceId() {
        return dbSourceId;
    }

    public void setDbSourceId(String dbSourceId) {
        this.dbSourceId = dbSourceId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableComment() {
        return tableComment;
    }

    public void setTableComment(String tableComment) {
        this.tableComment = tableComment;
    }

    public String getPlatformTableComment() {
        return platformTableComment;
    }

    public void setPlatformTableComment(String platformTableComment) {
        this.platformTableComment = platformTableComment;
    }

    public Integer getIsEffective() {
        return isEffective;
    }

    public void setIsEffective(Integer isEffective) {
        this.isEffective = isEffective;
    }

}

