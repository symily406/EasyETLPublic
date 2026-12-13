package com.easy.etl.redis.stream.handler;

import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.redis.stream.consumer.FlinkJobStatusConsumer;
import com.easy.etl.redis.stream.consumer.RunnerConsumer;
import com.easy.etl.redis.stream.container.BaseContainer;
import com.spring.boot.ext.kit.IpKit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class RedisStreamFlinJobStatusListener extends BaseContainer {

    @Resource
    private FlinkJobStatusConsumer flinkJobStatusConsumer;
    /**
     * 创建任务执行队列
     */
    @Bean
    public List<StreamMessageListenerContainer<String, ObjectRecord<String, String>>> flinkJobStatusMessageListenerContainers() {
        List<StreamMessageListenerContainer<String, ObjectRecord<String, String>>> containers = new ArrayList<>();
        StreamMessageListenerContainer<String, ObjectRecord<String, String>> listenerContainer = getListenerContainer();
        listenerContainer.receive(
                StreamOffset.create(GlobalConstant.flinkJobStatusKey, ReadOffset.from("0")),
                flinkJobStatusConsumer);
        listenerContainer.start();
        containers.add(listenerContainer);
        return containers;
    }

}
