const Enum = {
    // 其它
    TASK_OTHER: 9999999,
    // 运行成功
    SUCCED: 0,
    // 运行失败
    FAIL: -1,
    // 待分启动任务,Flink流处理有效
    TO_BE_START: 1000,
    // 待分配任务
    TO_BE_ALLOCATED: 1,
    // 已接收任务,等待分配资源
    ACCEPTED: 100,
    // 待执行任务
    TO_BE_EXECUTED: 2,
    // 正在执行任务
    RUN: 10,
    // 等待上游任务
    PARENT_RUN: 20,
    // 上游任务运行失败
    PARENT_FAIL: -20,
    // 任务正在停止
    WATE_TASK_STOP: 30,
    // 任务停止成功
    TASK_STOP: 40
};

export default {
    Enum
}