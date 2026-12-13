package com.easy.etl.redis.stream.consumer;

import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.em.MessagePushEnum;
import com.easy.etl.em.TaskStatusEnum;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.execute.service.IExecuteJobService;
import com.easy.etl.flink.FlinkDB;
import com.easy.etl.flink.em.JobEventTypeEnum;
import com.easy.etl.flink.em.JobStatusEnum;
import com.easy.etl.flink.http.model.JobStatus;
import com.easy.etl.flink.model.event.FlinkJobEvent;
import com.easy.etl.machine.model.Sys;
import com.easy.etl.redis.stream.service.RedisStreamService;
import com.spring.boot.ext.kit.jackson.JsonKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.stream.StreamListener;

import jakarta.annotation.Resource;
import org.springframework.util.ObjectUtils;

import java.util.Map;

public class FlinkJobStatusConsumer implements StreamListener<String, ObjectRecord<String, String>> {

    private static final Logger LOG = LoggerFactory.getLogger(FlinkJobStatusConsumer.class);

    @Resource
    private RedisStreamService redisStreamService;
    @Resource
    private IExecuteJobService executeJobService;


    @Override
    public void onMessage(ObjectRecord<String, String> message) {
        String stream = message.getStream();
        try {
            String messageBody = message.getValue();
            FlinkJobEvent jobEvent = JsonKit.parseObject(messageBody, FlinkJobEvent.class);
            LOG.info("接收到flink任务状态：" + messageBody);
            executeJobService.updateFlinkTaskStatus(jobEvent);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            redisStreamService.acknowledgeAndDelete(stream, GlobalConstant.consumerRunnerGroup, message);
        }
    }
}
