package com.easy.etl.redis;

import com.easy.etl.common.conf.Redis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 读取 Redis 连接参数，供提交给 Nomad 的作业使用。
 *
 * <p>注意：Spring Boot 3 的 Redis 配置前缀是 {@code spring.data.redis}（Boot 2 才是
 * {@code spring.redis}），这里必须与 application*.yml 中的前缀保持一致，
 * 否则取值会退回到默认值 localhost:6379。
 */
@Component
public class RedisConfigReader {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${spring.data.redis.database:0}")
    private int redisDatabase;

    @Value("${spring.data.redis.timeout:2000}")
    private int redisTimeout;

    @Value("${spring.data.redis.lettuce.pool.max-active:8}")
    private int redisMaxTotal;

    @Value("${spring.data.redis.lettuce.pool.max-idle:8}")
    private int redisMaxIdle;

    @Value("${spring.data.redis.lettuce.pool.min-idle:0}")
    private int redisMinIdle;

    private Redis redis;

    public String getRedisHost() {
        return redisHost;
    }

    public void setRedisHost(String redisHost) {
        this.redisHost = redisHost;
    }

    public int getRedisPort() {
        return redisPort;
    }

    public void setRedisPort(int redisPort) {
        this.redisPort = redisPort;
    }

    public String getRedisPassword() {
        return redisPassword;
    }

    public void setRedisPassword(String redisPassword) {
        this.redisPassword = redisPassword;
    }

    public int getRedisDatabase() {
        return redisDatabase;
    }

    public void setRedisDatabase(int redisDatabase) {
        this.redisDatabase = redisDatabase;
    }

    public int getRedisTimeout() {
        return redisTimeout;
    }

    public void setRedisTimeout(int redisTimeout) {
        this.redisTimeout = redisTimeout;
    }

    public int getRedisMaxTotal() {
        return redisMaxTotal;
    }

    public void setRedisMaxTotal(int redisMaxTotal) {
        this.redisMaxTotal = redisMaxTotal;
    }

    public int getRedisMaxIdle() {
        return redisMaxIdle;
    }

    public void setRedisMaxIdle(int redisMaxIdle) {
        this.redisMaxIdle = redisMaxIdle;
    }

    public int getRedisMinIdle() {
        return redisMinIdle;
    }

    public void setRedisMinIdle(int redisMinIdle) {
        this.redisMinIdle = redisMinIdle;
    }

    public Redis getRedis() {
        redis = new Redis();
        redis.setRedisHost(redisHost);
        redis.setRedisPort(redisPort);
        redis.setRedisPassword(redisPassword);
        redis.setRedisDatabase(redisDatabase);
        redis.setRedisTimeout(redisTimeout);
        redis.setRedisMaxTotal(redisMaxTotal);
        redis.setRedisMinIdle(redisMinIdle);
        redis.setRedisMaxIdle(redisMaxIdle);
        return redis;
    }
}
