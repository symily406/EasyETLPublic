package com.easy.etl.utils;

import cn.hutool.core.io.FileUtil;
import com.alibaba.druid.sql.dialect.spark.Spark;
import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.init.Config;
import com.easy.etl.em.ExecuteTaskTypeEnum;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import com.spring.boot.ext.kit.JwtKit;
import com.spring.boot.ext.kit.jackson.JsonKit;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.flink.runtime.operators.util.TaskConfig;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class JobUtils {


    public static String createJobServer(String jobId, String address) {
        String token = JwtKit.sign(GlobalConstant.jobClaimName, Config.token, GlobalConstant.jobSalt, GlobalConstant.jobTimeOut);
        return address.concat("/").concat(jobId).concat("/").concat(token);
    }

    /**
     * 创建脚本文件
     *
     * @param taskJobInfo
     */
    public static TaskJobInfo createScriptFile(TaskJobInfo taskJobInfo) {
        switch (ExecuteTaskTypeEnum.getExecuteTaskType(taskJobInfo.getTaskType())) {
            case SYNC://数据集成
                taskJobInfo.setScriptPath(taskJobInfo.getDatax().getScriptPath());
                break;
            case SPARK_SQL://脚本
            case SQL:
                taskJobInfo.setScriptPath(taskJobInfo.getSql().getScriptPath());
                break;
        }
        String folder = String.format("%s/%s", taskJobInfo.getScriptPath(), DateFormatUtils.format(new Date(), "yyyyMMdd"));
        FileUtil.mkdir(folder);
        String scriptFile = String.format("%s/%s.%s", folder, taskJobInfo.getJobId(), "json");
        FileUtil.writeString(taskJobInfo.getScriptContent(), scriptFile, Config.charset);
        taskJobInfo.setScriptFile(scriptFile);
        return taskJobInfo;
    }

    public static String syncCommand(TaskJobInfo taskJobInfo) {
        StringBuilder sync = new StringBuilder();
        sync.append(" -server ").append(" -Xms").append(taskJobInfo.getDatax().getDataxJvm()).append("m").append(" -Xmx").append(taskJobInfo.getDatax().getDataxJvm()).append("m");
        sync.append(" -XX:+HeapDumpOnOutOfMemoryError").append(" -Xms").append(taskJobInfo.getDatax().getDataxJvm()).append("m").append(" -Xmx").append(taskJobInfo.getDatax().getDataxJvm()).append("m");
        sync.append(" -XX:+HeapDumpOnOutOfMemoryError").append(" -XX:HeapDumpPath=").append(taskJobInfo.getDatax().getDataxPath()).append("/log");
        sync.append(" -Dloglevel=info -Dfile.encoding=UTF-8 -Dlogback.statusListenerClass=ch.qos.logback.core.status.NopStatusListener -Djava.security.egd=file:///dev/urandom");
        sync.append(" -Dlog.file.name=").append(taskJobInfo.getJobId());
        sync.append(" -Ddatax.home=").append(taskJobInfo.getDatax().getDataxPath());
        sync.append(" -Dlogback.configurationFile").append(taskJobInfo.getDatax().getDataxPath()).append("/conf/logback.xml");

        sync.append(" -classpath").append(" ").append(taskJobInfo.getDatax().getDataxPath());
        if (SystemUtils.IS_OS_WINDOWS) {
            sync.append("/lib/*");
        } else {
            sync.append("/lib/*:.");
        }
        sync.append(" com.alibaba.datax.core.Engine");
        sync.append(" -mode standalone");
        sync.append(" -jobid").append(" ").append(taskJobInfo.getJobId());
        sync.append(" -job").append(" ").append(taskJobInfo.getScriptFile());
        return sync.toString();
    }

    public static Map<String, Object> syncNomadJob(TaskJobInfo taskJobInfo) {
        List<String> commands = new ArrayList<>();
        commands.add("-server");
        commands.add("-Xms" + taskJobInfo.getDatax().getDataxJvm() + "m");
        commands.add("-Xmx" + taskJobInfo.getDatax().getDataxJvm() + "m");
        commands.add("-XX:+HeapDumpOnOutOfMemoryError");
        commands.add("-XX:HeapDumpPath=" + taskJobInfo.getDatax().getDataxPath());
        commands.add("-Dloglevel=info");
        commands.add("-Dfile.encoding=UTF-8");
        commands.add("-Dlogback.statusListenerClass=ch.qos.logback.core.status.NopStatusListener");
        commands.add("-Djava.security.egd=file:///dev/urandom");
        commands.add("-Daddax.home=" + taskJobInfo.getDatax().getDataxPath());
        commands.add("-Dlogback.configurationFile=" + taskJobInfo.getDatax().getDataxPath() + "/conf/logback.xml");
        commands.add("-Daddax.log=" + taskJobInfo.getDatax().getDataxPath() + "/log");
        commands.add("-DjobId=" + taskJobInfo.getJobId());
        commands.add("-Dlog.file.name=" + taskJobInfo.getJobId() + ".log");
        commands.add("-classpath");
        if (SystemUtils.IS_OS_WINDOWS) {
            commands.add(taskJobInfo.getDatax().getDataxPath() + "/lib/*");
        } else {
            commands.add(".:/etc/hbase/conf:" + taskJobInfo.getDatax().getDataxPath() + "/lib/*");
        }
        commands.add("com.wgzhao.addax.core.Engine");
        commands.add("-job");
        commands.add(taskJobInfo.getJobServer());
        System.out.println(listToCmdString(taskJobInfo, commands));
        return nomadJob(taskJobInfo, commands);
    }

    public static Map<String, Object> sqlNomadJob(TaskJobInfo taskJobInfo) {
        boolean isWindows = SystemUtils.IS_OS_WINDOWS;
        String pathSeparator = File.pathSeparator;
        List<String> commands = new ArrayList<>();
        commands.add("-server");
        commands.add("-Dfile.encoding=UTF-8");
        commands.add("-Dlogback.configurationFile=" + taskJobInfo.getSql().getLogbackPath());
        commands.add("-Djava.security.egd=file:///dev/urandom");
        commands.add("-Dlog.home=" + taskJobInfo.getSql().getLogPath());
        String memUnit = isWindows ? "M" : "m";
        commands.add("-Xms" + taskJobInfo.getSql().getExecuteXms() + memUnit);
        commands.add("-Xmx" + taskJobInfo.getSql().getExecuteXmx() + memUnit);
        commands.add("-cp");
        commands.add(taskJobInfo.getSql().getExecutePath() + pathSeparator + taskJobInfo.getSql().getLibPath());

        commands.add(taskJobInfo.getSql().getMainClass());
        commands.add("-jobId");
        commands.add(taskJobInfo.getJobId());
        commands.add("-taskId");
        commands.add(taskJobInfo.getTaskId());
        commands.add("-scriptUrl");
        commands.add(taskJobInfo.getJobServer());
        commands.add("-redisHost");
        commands.add(taskJobInfo.getRedis().getRedisHost());
        commands.add("-redisPort");
        commands.add(String.valueOf(taskJobInfo.getRedis().getRedisPort()));
        if (StringUtils.isNotBlank(taskJobInfo.getRedis().getRedisPassword())) {
            commands.add("-redisPassword");
            commands.add(taskJobInfo.getRedis().getRedisPassword());
        }
        commands.add("-redisDatabase");
        commands.add(String.valueOf(taskJobInfo.getRedis().getRedisDatabase()));

        System.out.println(listToCmdString(taskJobInfo, commands));
        return nomadJob(taskJobInfo, commands);
    }

    public static Map<String, Object> generalNomadJob(TaskJobInfo taskJobInfo) {
        boolean isWindows = SystemUtils.IS_OS_WINDOWS;
        String pathSeparator = File.pathSeparator;
        List<String> commands = new ArrayList<>();
        commands.add("-server");
        commands.add("-Dfile.encoding=UTF-8");
        commands.add("-Dlogback.configurationFile=" + taskJobInfo.getGeneral().getLogbackPath());
        commands.add("-Djava.security.egd=file:///dev/urandom");
        commands.add("-Dlog.home=" + taskJobInfo.getGeneral().getLogPath());
        String memUnit = isWindows ? "M" : "m";
        commands.add("-Xms" + taskJobInfo.getGeneral().getExecuteXms() + memUnit);
        commands.add("-Xmx" + taskJobInfo.getGeneral().getExecuteXmx() + memUnit);
        commands.add("-cp");
        commands.add(taskJobInfo.getGeneral().getExecutePath() + pathSeparator + taskJobInfo.getGeneral().getLibPath());

        commands.add(taskJobInfo.getGeneral().getMainClass());
        commands.add("-jobId");
        commands.add(taskJobInfo.getJobId());
        commands.add("-taskId");
        commands.add(taskJobInfo.getTaskId());
        commands.add("-scriptUrl");
        commands.add(taskJobInfo.getJobServer());
        commands.add("-redisHost");
        commands.add(taskJobInfo.getRedis().getRedisHost());
        commands.add("-redisPort");
        commands.add(String.valueOf(taskJobInfo.getRedis().getRedisPort()));
        if (StringUtils.isNotBlank(taskJobInfo.getRedis().getRedisPassword())) {
            commands.add("-redisPassword");
            commands.add(taskJobInfo.getRedis().getRedisPassword());
        }
        commands.add("-redisDatabase");
        commands.add(String.valueOf(taskJobInfo.getRedis().getRedisDatabase()));

        System.out.println(listToCmdString(taskJobInfo, commands));
        return nomadJob(taskJobInfo, commands);
    }

    public static Map<String, Object> nomadJob(TaskJobInfo taskJobInfo, List<String> commands) {
        // 1. Config 配置
        Map<String, Object> configMap = new LinkedHashMap<>();
        configMap.put("command", taskJobInfo.getBase().getJdkPath());
        configMap.put("args", commands);

        int diskSize = (taskJobInfo.getNomad().getMaxFileSize() * taskJobInfo.getNomad().getMaxFiles()) * 2;

        // 2. Resources 资源配置
        Map<String, Object> resourcesMap = new LinkedHashMap<>();
        resourcesMap.put("CPU", taskJobInfo.getDatax().getNomadCpu());
        resourcesMap.put("MemoryMB", taskJobInfo.getDatax().getNomadMemory());
        resourcesMap.put("DiskMB", diskSize);

        // 3. LogConfig 日志配置
        Map<String, Object> logConfigMap = new LinkedHashMap<>();
        logConfigMap.put("MaxFileSizeMB", taskJobInfo.getNomad().getMaxFileSize());
        logConfigMap.put("MaxFiles", taskJobInfo.getNomad().getMaxFiles());

        // 4. Task 任务配置
        Map<String, Object> taskMap = new LinkedHashMap<>();
        switch (ExecuteTaskTypeEnum.getExecuteTaskType(taskJobInfo.getTaskType())) {
            case SYNC:
                taskMap.put("Name", taskJobInfo.getDatax().getTaskName());
                taskMap.put("Driver", taskJobInfo.getDatax().getTaskDriver());
                break;
            case SQL:
            case SPARK_SQL:
                taskMap.put("Name", taskJobInfo.getSql().getTaskName());
                taskMap.put("Driver", taskJobInfo.getSql().getTaskDriver());
                break;
            case DB_METADATA:
            case ICEBERG_MAINTENANC:
                taskMap.put("Name", taskJobInfo.getGeneral().getTaskName());
                taskMap.put("Driver", taskJobInfo.getGeneral().getTaskDriver());
                break;
        }

        taskMap.put("Config", configMap);
        taskMap.put("Resources", resourcesMap);
        taskMap.put("LogConfig", logConfigMap);
        taskMap.put("KillTimeout", TimeUnit.SECONDS.toNanos(taskJobInfo.getNomad().getKillTimeout()));

        Map<String, Object> ephemeralDisk = new HashMap<>();
        ephemeralDisk.put("SizeMB", diskSize);
        ephemeralDisk.put("Migrate", false);
        ephemeralDisk.put("Sticky", false);


        // 5. TaskGroup 任务组配置
        Map<String, Object> taskGroupMap = new LinkedHashMap<>();
        taskGroupMap.put("Name", taskJobInfo.getDatax().getTaskGroupName());
        taskGroupMap.put("Count", 1);
        taskGroupMap.put("Tasks", Collections.singletonList(taskMap));
        taskGroupMap.put("EphemeralDisk", ephemeralDisk);

        // 6. Job 顶层配置
        Map<String, Object> jobMap = new LinkedHashMap<>();
        jobMap.put("ID", taskJobInfo.getJobId());
        jobMap.put("Name", taskJobInfo.getJobId());
        jobMap.put("Type", taskJobInfo.getDatax().getJobType());
        jobMap.put("Datacenters", Collections.singletonList(taskJobInfo.getDatax().getDatacenters()));
        jobMap.put("TaskGroups", Collections.singletonList(taskGroupMap));
        jobMap.put("Priority", taskJobInfo.getNomad().getPriority());
        jobMap.put("Namespace", taskJobInfo.getNomad().getNamespace());
        return jobMap;
    }


    public static String[] yarnCommand(TaskJobInfo taskJobInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append(taskJobInfo.getBase().getJdkPath());
        List<String> commands = new ArrayList<>();
        commands.add("--jar");
        commands.add(taskJobInfo.getYarn().getYarnPath());
        commands.add("--shell_command");
        switch (ExecuteTaskTypeEnum.getExecuteTaskType(taskJobInfo.getTaskType())) {
            case SYNC://数据集成
                sb.append(syncCommand(taskJobInfo));
                commands.add(sb.toString());
                commands.add("--appname");
                commands.add(taskJobInfo.getDatax().getDataxAppName());
                commands.add("--queue");
                commands.add(taskJobInfo.getDatax().getDataxQueue());
                break;
            case SQL://脚本
            case SPARK_SQL:
                sb.append(" -server -Dfile.encoding=UTF-8");
                sb.append(" -Dlogback.configurationFile=");
                sb.append(taskJobInfo.getSql().getLogbackPath());
                sb.append(" -Djava.security.egd=file:///dev/urandom ");
                sb.append(" -Dlog.home=").append(taskJobInfo.getSql().getLogPath());
                sb.append(" -Xms").append(taskJobInfo.getSql().getExecuteXms()).append("m").append(" -Xmx").append(taskJobInfo.getSql().getExecuteXms()).append("m");
                sb.append(" -cp ").append(taskJobInfo.getSql().getExecutePath());
                sb.append(":").append(taskJobInfo.getSql().getLibPath());
                sb.append(" ").append(taskJobInfo.getSql().getMainClass()).append(" ");
                sb.append(" -jobId ").append("'").append(taskJobInfo.getJobId()).append("'");
                sb.append(" -taskId ").append("'").append(taskJobInfo.getTaskId()).append("'");
                sb.append(" -dbSourceId ").append("'").append(taskJobInfo.getDbSourceId()).append("'");
                sb.append(" -jdbcUrl ").append("'").append(taskJobInfo.getJdbcUrl()).append("'");
                sb.append(" -jdbcDrive ").append(taskJobInfo.getJdbcDrive());
                sb.append(" -userName ").append("'").append(taskJobInfo.getUserName()).append("'");
                sb.append(" -password ").append("'").append(taskJobInfo.getPassword()).append("'");
                sb.append(" -scriptFilePath ").append("'").append(taskJobInfo.getScriptFile()).append("'");
                sb.append(" -hasResult ").append(taskJobInfo.getHasResult());
                sb.append(" -ip ").append(taskJobInfo.getIp());
                sb.append(" -redisHost ").append(taskJobInfo.getRedis().getRedisHost());
                sb.append(" -redisPort ").append(taskJobInfo.getRedis().getRedisPort());
                if (StringUtils.isNotBlank(taskJobInfo.getRedis().getRedisPassword())) {
                    sb.append(" -redisPassword ").append("'").append(taskJobInfo.getRedis().getRedisPassword()).append("'");
                }
                sb.append(" -redisDatabase ").append(taskJobInfo.getRedis().getRedisDatabase());
                sb.append(" -redisTimeout ").append(taskJobInfo.getRedis().getRedisTimeout());
                sb.append(" -redisMaxTotal ").append(taskJobInfo.getRedis().getRedisMaxTotal());
                sb.append(" -redisMaxIdle ").append(taskJobInfo.getRedis().getRedisMaxIdle());
                sb.append(" -redisMinIdle ").append(taskJobInfo.getRedis().getRedisMinIdle());
                commands.add(sb.toString());
                commands.add("--appname");
                commands.add(taskJobInfo.getSql().getExecuteAppName());
                commands.add("--queue");
                commands.add(taskJobInfo.getSql().getExecuteQueue());
                break;
            default:
        }
        commands.add("--num_containers");
        commands.add(taskJobInfo.getYarn().getNumContainers().toString());
        commands.add("--container_memory");
        commands.add(taskJobInfo.getYarn().getContainerMemory().toString());
        commands.add("--container_vcores");
        commands.add(taskJobInfo.getYarn().getContainerVcores().toString());
        commands.add("--master_memory");
        commands.add(taskJobInfo.getYarn().getMasterMemory().toString());
        commands.add("--master_vcores");
        commands.add(taskJobInfo.getYarn().getMasterVcores().toString());
        commands.add("--priority");
        commands.add(taskJobInfo.getYarn().getPriority().toString());
        System.out.println(sb.toString());
        return Arrays.copyOf(commands.toArray(), commands.size(), String[].class);
    }

    /**
     * 将 List<String> 转换为跨平台的命令行字符串
     *
     * @return 拼接好的命令行字符串
     */
    public static String listToCmdString(TaskJobInfo taskJobInfo, List<String> cmds) {

        if (cmds == null || cmds.isEmpty()) {
            return "";
        }
        List<String> commandList = new ArrayList<>();
        if (taskJobInfo != null) {
            commandList.add(taskJobInfo.getBase().getJdkPath());
        }
        commandList.addAll(cmds);

        boolean isWindows = SystemUtils.IS_OS_WINDOWS;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < commandList.size(); i++) {
            String arg = commandList.get(i);

            boolean needQuotes = arg.contains(" ") || arg.contains("\t") ||
                    arg.contains("&") || arg.contains("|") ||
                    arg.contains("<") || arg.contains(">") ||
                    arg.contains(";") || arg.isEmpty();

            if (isWindows) {
                if (needQuotes) {
                    sb.append("\"").append(arg.replace("\"", "\\\"")).append("\"");
                } else {
                    sb.append(arg);
                }
            } else {
                if (needQuotes || arg.contains("'")) {
                    sb.append("'").append(arg.replace("'", "'\\''")).append("'");
                } else {
                    sb.append(arg);
                }
            }

            if (i < commandList.size() - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }
}
