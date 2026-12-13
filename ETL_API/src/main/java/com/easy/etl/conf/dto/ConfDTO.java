package com.easy.etl.conf.dto;

import com.easy.etl.conf.entity.*;

/**
*  系统配置-数据传输对象实体类
 * @author 邵勇
 * @time 2025-10-08
 */
public class ConfDTO extends Conf{
    private String conf;
    private String confDatax;
    private String confSql;
    private String confGeneral;
    private String confYarn;
    private String confBase;

    private String confStore;

    private String confFlink;

    private String confNomad;

    public String getConf() {
        return conf;
    }

    public void setConf(String conf) {
        this.conf = conf;
    }

    public String getConfDatax() {
        return confDatax;
    }

    public void setConfDatax(String confDatax) {
        this.confDatax = confDatax;
    }

    public String getConfSql() {
        return confSql;
    }

    public void setConfSql(String confSql) {
        this.confSql = confSql;
    }

    public String getConfGeneral() {
        return confGeneral;
    }

    public void setConfGeneral(String confGeneral) {
        this.confGeneral = confGeneral;
    }

    public String getConfYarn() {
        return confYarn;
    }

    public void setConfYarn(String confYarn) {
        this.confYarn = confYarn;
    }

    public String getConfBase() {
        return confBase;
    }

    public void setConfBase(String confBase) {
        this.confBase = confBase;
    }

    public String getConfStore() {
        return confStore;
    }

    public void setConfStore(String confStore) {
        this.confStore = confStore;
    }

    public String getConfFlink() {
        return confFlink;
    }

    public void setConfFlink(String confFlink) {
        this.confFlink = confFlink;
    }

    public String getConfNomad() {
        return confNomad;
    }

    public void setConfNomad(String confNomad) {
        this.confNomad = confNomad;
    }
}

