package com.easy.etl.dbSource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.core.entity.BaseEntity;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

/**
 * 数据源表字段-实体类
 *
 * @author 邵勇
 * @table TD_DB_SOURCE_TABLE_COLUMN
 * @time 2025-10-08
 */
@TableName(value = "TD_DB_SOURCE_TABLE_COLUMN", autoResultMap = true)
public class DbSourceTableColumn extends BaseEntity {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "COLUMN_ID", type = IdType.ASSIGN_ID)
    private String columnId;

    @TableField(value = "TABLE_ID")
    private String tableId;
    
    @TableField(value = "DB_SOURCE_ID")
    private String dbSourceId;
    
    @TableField(value = "COLUMN_NAME")
    private String columnName;
    
    @TableField(value = "COLUMN_TYPE")
    private String columnType;
    
    @TableField(value = "COLUMN_LENGTH")
    private String columnLength;
    
    @TableField(value = "COLUMN_POINT")
    private String columnPoint;
    
    @TableField(value = "ENABLE_EMPTY")
    private Integer enableEmpty;
    
    @TableField(value = "IS_PRIMARY_KEY")
    private Integer isPrimaryKey;
    
    @TableField(value = "COLUMN_COMMENT")
    private String columnComment;
    
    @TableField(value = "PLATFORM_COLUMN_COMMENT")
    private String platformColumnComment;
    
    @TableField(value = "IS_EFFECTIVE")
    private Integer isEffective;

    public DbSourceTableColumn() {
        super();
    }

    public String getColumnId() {
        return columnId;
    }

    public void setColumnId(String columnId) {
        this.columnId = columnId;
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

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnType() {
        return columnType;
    }

    public void setColumnType(String columnType) {
        this.columnType = columnType;
    }

    public String getColumnLength() {
        return columnLength;
    }

    public void setColumnLength(String columnLength) {
        this.columnLength = columnLength;
    }

    public String getColumnPoint() {
        return columnPoint;
    }

    public void setColumnPoint(String columnPoint) {
        this.columnPoint = columnPoint;
    }

    public Integer getEnableEmpty() {
        return enableEmpty;
    }

    public void setEnableEmpty(Integer enableEmpty) {
        this.enableEmpty = enableEmpty;
    }

    public Integer getIsPrimaryKey() {
        return isPrimaryKey;
    }

    public void setIsPrimaryKey(Integer isPrimaryKey) {
        this.isPrimaryKey = isPrimaryKey;
    }

    public String getColumnComment() {
        return columnComment;
    }

    public void setColumnComment(String columnComment) {
        this.columnComment = columnComment;
    }

    public String getPlatformColumnComment() {
        return platformColumnComment;
    }

    public void setPlatformColumnComment(String platformColumnComment) {
        this.platformColumnComment = platformColumnComment;
    }

    public Integer getIsEffective() {
        return isEffective;
    }

    public void setIsEffective(Integer isEffective) {
        this.isEffective = isEffective;
    }

}

