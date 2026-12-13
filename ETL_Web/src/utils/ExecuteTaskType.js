// 任务类型字典
const Enum = {
	UNKNOWN_TASK: 0,
	// 同步任务
	SYNC: 1,
	// Spark SQL
	SPARK_SQL: 2,
	// SQL
	SQL: 3,
	// Flink SQL
	FLINK_SQL: 4,
	// 工作流
	WORKFLOW: 5,
	//取消任务
	CANCEL_TASK: 10
};

export default {
	Enum
}