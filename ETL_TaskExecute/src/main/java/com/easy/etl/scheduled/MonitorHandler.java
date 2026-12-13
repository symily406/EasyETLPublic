package com.easy.etl.scheduled;

import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.init.Config;
import com.easy.etl.core.init.Monitor;
import com.easy.etl.core.init.Zk;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import jakarta.annotation.Resource;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class MonitorHandler {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    private AtomicBoolean isRunning = new AtomicBoolean(false);

    @Scheduled(cron = GlobalConstant.monitorCorn)
    @Async(GlobalConstant.executorThreadPool)
    public void run() {
        if (isRunning.get()) {
            return;
        }
        Zk.initExecuteMaster();
        Config.isExecuteMaster = Zk.isExecuteMaster();
        Config.executeMasterIp = Zk.getExecuteMaster();
        isRunning.set(true);
        Monitor.monitor(stringRedisTemplate);
        isRunning.set(false);
    }
}
