<template>
	<div class="dashboard-container">
		<el-scrollbar wrap-class="scrollbar-wrapper" class="dashboard-scrollbar">
			<div class="dashboard-inner">
				<!-- 顶部标题栏 -->
				<div class="page-header">
					<div class="header-left">
						<h1 class="header-title">EasyETL</h1>
						<span class="header-desc">一站式数据同步 · 脚本开发 · 实时计算 · 工作流编排</span>
					</div>
					<div class="header-stats">
						<div class="stat-item">
							<span class="stat-num">10+</span>
							<span class="stat-label">数据源支持</span>
						</div>
						<div class="stat-item">
							<span class="stat-num">200+</span>
							<span class="stat-label">同步任务</span>
						</div>
						<div class="stat-item">
							<span class="stat-num">99.9%</span>
							<span class="stat-label">任务稳定性</span>
						</div>
					</div>
				</div>

				<!-- 功能模块标题 -->
				<div class="section-header">
					<span class="section-title">核心功能</span>
					<span class="section-desc">四大模块覆盖数据链路全生命周期</span>
				</div>

				<!-- 四大功能卡片 -->
				<div class="feature-grid">

					<!-- 1. 数据集成 -->
					<div class="feature-card" @click="goDataSync">
						<div class="card-top">
							<div class="card-icon icon-sync"><i class="el-icon-refresh"></i></div>
							<span class="card-badge">DataX</span>
						</div>
						<div class="card-body">
							<h3 class="card-title">数据集成</h3>
							<p class="card-desc">基于 DataX 框架的高性能数据同步引擎，支持 MySQL、Oracle、PostgreSQL、Hive 等多种数据源之间的异构数据同步。</p>
							<div class="card-tags">
								<span class="tag tag-sync">MySQL</span>
								<span class="tag tag-sync">Oracle</span>
								<span class="tag tag-sync">Hive</span>
							</div>
						</div>
						<div class="card-footer">
							<span>进入模块</span>
							<i class="el-icon-arrow-right"></i>
						</div>
					</div>

					<!-- 2. 脚本开发 -->
					<div class="feature-card" @click="goScriptDev">
						<div class="card-top">
							<div class="card-icon icon-script"><i class="el-icon-document"></i></div>
							<span class="card-badge">Script</span>
						</div>
						<div class="card-body">
							<h3 class="card-title">脚本开发</h3>
							<p class="card-desc">在线编写与管理各类数据处理脚本，支持 SQL 脚本，提供语法高亮、参数配置、结果预览与版本管理，让数据加工逻辑即写即用。</p>
							<div class="card-tags">
								<span class="tag tag-script">SQL 脚本</span>
								<span class="tag tag-script">语法校验</span>
								<span class="tag tag-script">版本管理</span>
							</div>
						</div>
						<div class="card-footer">
							<span>进入模块</span>
							<i class="el-icon-arrow-right"></i>
						</div>
					</div>

					<!-- 3. Flink 任务 -->
					<div class="feature-card" @click="goFlinkTask">
						<div class="card-top">
							<div class="card-icon icon-flink"><i class="el-icon-cpu"></i></div>
							<span class="card-badge">Streaming</span>
						</div>
						<div class="card-body">
							<h3 class="card-title">Flink 任务</h3>
							<p class="card-desc">基于 Apache Flink 的实时流计算平台，支持 SQL、DataStream API 多种开发模式，提供从任务提交、监控到运维的全链路服务。</p>
							<div class="card-tags">
								<span class="tag tag-flink">实时计算</span>
								<span class="tag tag-flink">SQL 开发</span>
								<span class="tag tag-flink">CDC 同步</span>
								<span class="tag tag-flink">状态管理</span>
							</div>
						</div>
						<div class="card-footer">
							<span>进入模块</span>
							<i class="el-icon-arrow-right"></i>
						</div>
					</div>

					<!-- 4. 数据开发 -->
					<div class="feature-card" @click="goDataDev">
						<div class="card-top">
							<div class="card-icon icon-dev"><i class="el-icon-share"></i></div>
							<span class="card-badge">Workflow</span>
						</div>
						<div class="card-body">
							<h3 class="card-title">数据开发</h3>
							<p class="card-desc">以可视化工作流的方式编排数据同步、脚本开发、实时计算全流程，拖拽式 DAG 画布，支持定时调度与依赖管理，让数据流水线搭建像拼图一样简单。</p>
							<div class="card-tags">
								<span class="tag tag-dev">可视化编排</span>
								<span class="tag tag-dev">DAG 画布</span>
								<span class="tag tag-dev">定时调度</span>
								<span class="tag tag-dev">依赖管理</span>
							</div>
						</div>
						<div class="card-footer">
							<span>开始创建工作流</span>
							<i class="el-icon-arrow-right"></i>
						</div>
					</div>

				</div>

				<!-- 流程说明 -->
				<div class="section-header">
					<span class="section-title">数据流转全链路</span>
					<span class="section-desc">从数据采集到价值输出，一站式贯通</span>
				</div>

				<div class="flow-chart">
					<div class="flow-node">
						<div class="flow-icon icon-sync"><i class="el-icon-refresh"></i></div>
						<div class="flow-label">数据同步</div>
						<div class="flow-desc">多源异构数据采集</div>
					</div>
					<div class="flow-arrow"><i class="el-icon-arrow-right"></i></div>
					<div class="flow-node">
						<div class="flow-icon icon-script"><i class="el-icon-document"></i></div>
						<div class="flow-label">脚本开发</div>
						<div class="flow-desc">SQL 脚本</div>
					</div>
					<div class="flow-arrow"><i class="el-icon-arrow-right"></i></div>
					<div class="flow-node">
						<div class="flow-icon icon-flink"><i class="el-icon-cpu"></i></div>
						<div class="flow-label">Flink 实时</div>
						<div class="flow-desc">流式计算 · CDC</div>
					</div>
					<div class="flow-arrow"><i class="el-icon-arrow-right"></i></div>
					<div class="flow-node">
						<div class="flow-icon icon-dev"><i class="el-icon-share"></i></div>
						<div class="flow-label">工作流编排</div>
						<div class="flow-desc">全流程 DAG 调度</div>
					</div>
				</div>

			</div>
		</el-scrollbar>
	</div>
</template>

<script>
import { mapState } from 'vuex'
export default {
	name: "operationDashboard",
	components: {},
	props: {},
	computed: {
		...mapState({
			contentHeight: state => state.global.contentHeight
		}),
	},
	data() {
		return {}
	},
	mounted() { },
	created() { },
	methods: {
		goDataSync() {
			this.callParent(0, 'dataSync');
		},
		goScriptDev() {
			this.callParent(1, 'scriptDev');
		},
		goFlinkTask() {
			this.callParent(2, 'flinkTask');
		},
		goDataDev() {
			this.callParent(3, 'dataDev');
		},
		callParent(index, name) {
			window.parent.postMessage(
				{
					type: 'CALL_PARENT_METHOD',
					payload: { tabIndex: index, name: name }
				},
				window.location.origin
			);
		}
	}
}
</script>

<style lang="scss" scoped>
.dashboard-container {
	width: 100%;
	height: 100%;
	background: #f0f2f5;
	overflow: hidden;
}

/* el-scrollbar 撑满父容器 */
.dashboard-scrollbar {
	height: 100%;
	width: 100%;
}

.dashboard-inner {
	padding: 20px 24px 24px;
	width: 100%;
	box-sizing: border-box;
	overflow-x: hidden;
}

/* 隐藏 el-scrollbar 横向滚动条 */
.dashboard-container>>>.el-scrollbar__wrap {
	overflow-x: hidden !important;
}

.dashboard-container>>>.el-scrollbar__bar.is-horizontal {
	display: none !important;
}

.dashboard-container>>>.scrollbar-wrapper.is-horizontal {
	display: none;
}

/* ========== 顶部标题栏 ========== */
.page-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	flex-wrap: wrap;
	gap: 16px;
	padding: 16px 20px;
	margin-bottom: 20px;
	background: #fff;
	border: 1px solid #e4e7ed;
	border-radius: 4px;
}

.header-left {
	display: flex;
	align-items: baseline;
	gap: 12px;
	flex-wrap: wrap;
}

.header-title {
	margin: 0;
	font-size: 18px;
	font-weight: 600;
	color: #303133;
}

.header-desc {
	font-size: 13px;
	color: #909399;
}

.header-stats {
	display: flex;
	align-items: center;
	gap: 32px;
}

.stat-item {
	display: flex;
	flex-direction: column;
	align-items: center;
}

.stat-num {
	color: #303133;
	font-size: 20px;
	font-weight: 600;
	line-height: 1.2;
}

.stat-label {
	color: #909399;
	font-size: 12px;
	margin-top: 2px;
}

/* ========== 区块标题 ========== */
.section-header {
	display: flex;
	align-items: baseline;
	gap: 12px;
	margin-bottom: 12px;
}

.section-title {
	font-size: 15px;
	font-weight: 600;
	color: #303133;
	position: relative;
	padding-left: 10px;
}

.section-title::before {
	content: '';
	position: absolute;
	left: 0;
	top: 3px;
	bottom: 3px;
	width: 3px;
	background: #409eff;
	border-radius: 1px;
}

.section-desc {
	font-size: 13px;
	color: #909399;
}

/* ========== 功能卡片 ========== */
.feature-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 16px;
	margin-bottom: 28px;
}

.feature-card {
	background: #fff;
	border: 1px solid #e4e7ed;
	border-radius: 4px;
	cursor: pointer;
	display: flex;
	flex-direction: column;
	transition: border-color 0.15s ease;
}

.feature-card:hover {
	border-color: #409eff;
}

.card-top {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 18px 20px 0;
}

.card-icon {
	width: 40px;
	height: 40px;
	border-radius: 4px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.card-icon i {
	font-size: 20px;
	color: #fff;
}

.icon-sync {
	background: #409eff;
}

.icon-script {
	background: #67c23a;
}

.icon-flink {
	background: #e6a23c;
}

.icon-dev {
	background: #909399;
}

.card-badge {
	background: #f4f4f5;
	color: #909399;
	font-size: 12px;
	padding: 2px 10px;
	border-radius: 2px;
}

.card-body {
	padding: 14px 20px 16px;
	flex: 1;
}

.card-title {
	font-size: 15px;
	font-weight: 600;
	color: #303133;
	margin: 0 0 8px;
}

.card-desc {
	font-size: 13px;
	color: #909399;
	line-height: 1.7;
	margin: 0 0 12px;
	min-height: 66px;
}

.card-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 6px;
}

.card-tags .tag {
	font-size: 12px;
	padding: 2px 8px;
	border-radius: 2px;
	background: #f4f4f5;
	color: #909399;
}

.tag-sync {
	color: #409eff;
	background: #ecf5ff;
}

.tag-script {
	color: #67c23a;
	background: #f0f9eb;
}

.tag-flink {
	color: #e6a23c;
	background: #fdf6ec;
}

.tag-dev {
	color: #909399;
	background: #f4f4f5;
}

.card-footer {
	padding: 10px 20px;
	border-top: 1px solid #ebeef5;
	display: flex;
	align-items: center;
	justify-content: space-between;
	color: #909399;
	font-size: 13px;
	transition: color 0.15s;
}

.feature-card:hover .card-footer {
	color: #409eff;
}

.card-footer i {
	font-size: 14px;
	transition: transform 0.15s;
}

.feature-card:hover .card-footer i {
	transform: translateX(3px);
}

/* ========== 流程链路 ========== */
.flow-chart {
	background: #fff;
	border: 1px solid #e4e7ed;
	border-radius: 4px;
	padding: 26px 32px;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 16px;
}

.flow-node {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8px;
	flex: 1;
	max-width: 180px;
}

.flow-icon {
	width: 44px;
	height: 44px;
	border-radius: 4px;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 20px;
	color: #fff;
}

.flow-label {
	font-size: 14px;
	font-weight: 500;
	color: #303133;
}

.flow-desc {
	font-size: 12px;
	color: #909399;
	text-align: center;
}

.flow-arrow {
	color: #c0c4cc;
	font-size: 16px;
}

/* ========== 响应式 ========== */
@media (max-width: 1200px) {
	.feature-grid {
		grid-template-columns: repeat(2, 1fr);
	}
}

@media (max-width: 768px) {
	.page-header {
		flex-direction: column;
		align-items: flex-start;
	}

	.header-stats {
		gap: 24px;
	}

	.feature-grid {
		grid-template-columns: 1fr;
	}

	.flow-chart {
		flex-direction: column;
	}

	.flow-arrow {
		transform: rotate(90deg);
	}
}
</style>
