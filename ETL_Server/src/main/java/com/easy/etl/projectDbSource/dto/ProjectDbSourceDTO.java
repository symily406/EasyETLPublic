package com.easy.etl.projectDbSource.dto;

import com.easy.etl.common.db.em.DbSourceEnum;
import com.easy.etl.projectDbSource.entity.ProjectDbSource;
import org.apache.arrow.flatbuf.Int;

import java.util.List;

/**
 * 引用的数据源-数据传输对象实体类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public class ProjectDbSourceDTO extends ProjectDbSource {
    private String projectName;
    private String searchKey;
    private String sourceTypeId;

    private List<Integer> dbSourceTypes;

    private Integer workSpaceType;

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getSearchKey() {
        return searchKey;
    }

    public void setSearchKey(String searchKey) {
        this.searchKey = searchKey;
    }

    public String getSourceTypeId() {
        return sourceTypeId;
    }

    public void setSourceTypeId(String sourceTypeId) {
        this.sourceTypeId = sourceTypeId;
    }

    public List<Integer> getDbSourceTypes() {
        return dbSourceTypes;
    }

    public void setDbSourceTypes(List<Integer> dbSourceTypes) {
        this.dbSourceTypes = dbSourceTypes;
    }

    public Integer getWorkSpaceType() {
        return workSpaceType;
    }

    public void setWorkSpaceType(Integer workSpaceType) {
        this.workSpaceType = workSpaceType;
    }
}

