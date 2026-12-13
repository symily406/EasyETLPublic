// Savepoint策略
const Enum = {
    // 禁用Savepoint
	DISABLED: -1,
    // 最新的Savepoint
	LATEST: 1,
    // 最早的Savepoint
    EARLIEST:2,
    // 指定的Savepoint
    SPECIFIED:3
};

export default {
	Enum
}