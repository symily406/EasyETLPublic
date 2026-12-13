package com.easy.etl.batchTask.batchProjectLayerTaskRead.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.easy.etl.datax.model.ReaderAndWriter;
import org.hibernate.validator.constraints.Length;

/**
 * 批处理分层任务来源-视图实体类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public class BatchProjectLayerTaskReadVo extends ReaderAndWriter {
    
    private Integer fetchSize;

    private String splitPk;

    private String queryCondition;

    public String getSplitPk() {
        return splitPk;
    }

    public void setSplitPk(String splitPk) {
        this.splitPk = splitPk;
    }

    public String getQueryCondition() {
        return queryCondition;
    }

    public void setQueryCondition(String queryCondition) {
        this.queryCondition = queryCondition;
    }

    public Integer getFetchSize() {
        return fetchSize;
    }

    public void setFetchSize(Integer fetchSize) {
        this.fetchSize = fetchSize;
    }

}

