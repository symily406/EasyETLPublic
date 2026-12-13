<template>
	<div class="card-container" v-loading="loading">
		<el-scrollbar wrap-class="scrollbar-wrapper" :style="{height: contentHeight+'px'}">
			<div class="dashboard-inner">
				<!-- ===== 顶部标题栏 ===== -->
				<div class="page-header">
					<div class="header-left">
						<h2 class="page-title">项目总览</h2>
						<span class="page-desc">实时监控各项目任务执行情况与数据源接入状态</span>
					</div>
					<div class="header-stats">
						<div class="stat-item">
							<span class="stat-value">{{ overview.projectCount }}</span>
							<span class="stat-label">项目总数</span>
						</div>
						<div class="stat-item">
							<span class="stat-value">{{ overview.totalTask }}</span>
							<span class="stat-label">任务总量</span>
						</div>
						<div class="stat-item">
							<span class="stat-value">{{ overview.dbSourceCount }}</span>
							<span class="stat-label">数据源</span>
						</div>
						<div class="stat-item stat-item-danger">
							<span class="stat-value">{{ overview.totalFail }}</span>
							<span class="stat-label">今日失败</span>
						</div>
					</div>
				</div>

				<!-- ===== 项目列表 ===== -->
				<div class="project-list" v-if="tableData && tableData.length">
					<div class="project-row" v-for="(item, index) in tableData" :key="item.id">
						<!-- 左：项目标识 -->
						<div class="col-project">
							<div class="project-avatar" :class="'theme-' + (index % 4)">
								<i class="el-icon-folder-opened"></i>
							</div>
							<div class="project-info">
								<div class="project-name" :title="item.projectName">{{ item.projectName }}</div>
								<div class="project-sub">
									<span class="sub-tag" :class="{ 'is-danger': item.failTask > 0 }">
										失败 {{ item.failTask }}
									</span>
									<span class="sub-text">数据源 {{ item.dbSourceNum }}</span>
								</div>
							</div>
						</div>

						<!-- 中：工作空间 -->
						<div class="col-workspace">
							<div class="ws-list" v-if="item.memberWorkSpaceVos && item.memberWorkSpaceVos.length">
								<div class="ws-chip" v-for="(memberWorkSpace, wsIndex) in item.memberWorkSpaceVos"
									:key="wsIndex" @click="openWin(memberWorkSpace)"
									:title="memberWorkSpace.workSpaceName + ' · 任务 ' + memberWorkSpace.taskNum + ' · 失败 ' + memberWorkSpace.failTaskNum">
									<span class="ws-chip-name">{{ memberWorkSpace.workSpaceName }}</span>
									<span class="ws-chip-task">{{ memberWorkSpace.taskNum }}</span>
									<span class="ws-chip-fail" :class="{ 'is-danger': memberWorkSpace.failTaskNum > 0 }">
										{{ memberWorkSpace.failTaskNum }}
									</span>
								</div>
							</div>
							<span class="ws-none" v-else>暂无工作空间</span>
						</div>

						<!-- 右：任务量 + 操作 -->
						<div class="col-task">
							<div class="task-num">
								<span class="task-value">{{ item.totalTask }}</span>
								<span class="task-label">总任务量</span>
							</div>
							<el-button type="text" class="action-btn" @click="openWin(item)">
								进入项目
								<i class="el-icon-arrow-right"></i>
							</el-button>
						</div>
					</div>
				</div>

				<!-- 空状态 -->
				<div class="empty-wrap" v-else-if="!loading">
					<i class="el-icon-folder-opened empty-icon"></i>
					<p class="empty-text">暂无项目数据</p>
					<p class="empty-sub">请先在项目中创建任务后查看</p>
				</div>
			</div>
		</el-scrollbar>
	</div>
</template>
<script>
	import {
		indexMixin
	} from "@/mixins/mixins";
	import {
		mapState
	} from 'vuex'
	export default {
		name: "dashboard",
		components: {

		},
		props: {

		},
		computed: {
			...mapState({
				contentHeight: state => state.global.contentHeight
			}),
			// 顶部总览统计
			overview() {
				const list = this.tableData || [];
				return {
					projectCount: list.length,
					totalTask: list.reduce((sum, item) => sum + (item.totalTask || 0), 0),
					totalFail: list.reduce((sum, item) => sum + (item.failTask || 0), 0),
					dbSourceCount: list.reduce((sum, item) => sum + (item.dbSourceNum || 0), 0)
				};
			}
		},
		mixins: [indexMixin],
		data() {
			return {
				queryParams: {
					searchKey: ''
				}
			}
		},
		mounted() {

		},
		created() {
			this.initData(this.queryParams);
		},
		methods: {
			initData(queryParams) {
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/etl/project/queryIndexPage", this.addPageParam(
					queryParams, this
					.page)).then(res => {
					this.loading = false;
					this.page = this.$app.extend(this.page, this.$app.setPage(res.data));
					this.tableData = res.data.records;
				}).catch(error => {
					this.loading = false;
				});
			},
			handleRoute(projectId, calculateTypes) {
				this.$router.push({
					path: "/workSpace/dataIntegration/",
					query: {
						"projectId": projectId,
						"calculateTypes": calculateTypes
					}
				});
			},
			openWin(row) {
				const {
					href
				} = this.$router.resolve({
					path: '/workSpace/index',
					query: {
						projectId: row.projectId,
						projectWorkSpaceId: row.projectWorkSpaceId,
						workSpaceType: row.workSpaceType
					}
				});
				window.open(href, '_blank');
			},
			getContentPath() {
				return this.$app.global.etlPath;
			}
		}
	}
</script>
<style lang="scss" scoped>
	.card-container {
		width: 100%;
		height: 100%;
		background: #f0f2f5;
	}
	.dashboard-inner {
		padding: 20px 24px 24px;
		width: 100%;
		box-sizing: border-box;
	}
	/* 隐藏横向滚动条 */
	.card-container >>> .el-scrollbar__wrap {
		overflow-x: hidden !important;
	}
	.card-container >>> .el-scrollbar__bar.is-horizontal {
		display: none !important;
	}
	.card-container >>> .scrollbar-wrapper.is-horizontal {
		display: none;
	}

	/* ===== 顶部标题栏（扁平：纯色块 + 细边） ===== */
	.page-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		flex-wrap: wrap;
		gap: 16px;
		padding: 16px 20px;
		margin-bottom: 12px;
		background: #fff;
		border: 1px solid #e4e7ed;
		border-radius: 4px;
	}
	.header-left {
		display: flex;
		align-items: baseline;
		gap: 12px;
	}
	.page-title {
		margin: 0;
		font-size: 18px;
		font-weight: 600;
		color: #303133;
	}
	.page-desc {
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
	.stat-value {
		font-size: 20px;
		font-weight: 600;
		line-height: 1.2;
		color: #303133;
	}
	.stat-item-danger .stat-value {
		color: #f56c6c;
	}
	.stat-label {
		font-size: 12px;
		color: #909399;
		margin-top: 2px;
	}

	/* ===== 项目行（列表式扁平） ===== */
	.project-list {
		background: #fff;
		border: 1px solid #e4e7ed;
		border-radius: 4px;
	}
	.project-row {
		display: flex;
		align-items: center;
		gap: 20px;
		padding: 14px 20px;
		border-bottom: 1px solid #ebeef5;
		transition: background-color 0.15s ease;
		&:last-child {
			border-bottom: none;
		}
		&:hover {
			background: #f7f9fc;
		}
	}
	/* 左：项目 */
	.col-project {
		display: flex;
		align-items: center;
		gap: 12px;
		width: 260px;
		flex-shrink: 0;
	}
	.project-avatar {
		width: 40px;
		height: 40px;
		border-radius: 4px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 18px;
		color: #fff;
		background: #409eff;
		&.theme-1 {
			background: #67c23a;
		}
		&.theme-2 {
			background: #e6a23c;
		}
		&.theme-3 {
			background: #909399;
		}
	}
	.project-info {
		min-width: 0;
	}
	.project-name {
		font-size: 14px;
		font-weight: 500;
		color: #303133;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
	.project-sub {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-top: 3px;
	}
	.sub-tag {
		font-size: 12px;
		color: #909399;
		background: #f4f4f5;
		border-radius: 2px;
		padding: 1px 6px;
		&.is-danger {
			color: #fff;
			background: #f56c6c;
		}
	}
	.sub-text {
		font-size: 12px;
		color: #c0c4cc;
	}

	/* 中：工作空间 */
	.col-workspace {
		flex: 1;
		min-width: 0;
	}
	.ws-list {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
	}
	.ws-chip {
		display: flex;
		align-items: center;
		gap: 8px;
		height: 28px;
		padding: 0 10px;
		font-size: 12px;
		color: #606266;
		background: #f4f4f5;
		border: 1px solid #e9e9eb;
		border-radius: 4px;
		cursor: pointer;
		transition: color 0.15s ease, border-color 0.15s ease, background-color 0.15s ease;
		&:hover {
			color: #409eff;
			border-color: #409eff;
			background: #ecf5ff;
		}
	}
	.ws-chip-name {
		max-width: 160px;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
	.ws-chip-task {
		color: #909399;
	}
	.ws-chip-fail {
		min-width: 18px;
		text-align: center;
		color: #909399;
		background: #e9e9eb;
		border-radius: 2px;
		padding: 0 5px;
		&.is-danger {
			color: #fff;
			background: #f56c6c;
		}
	}
	.ws-none {
		font-size: 12px;
		color: #c0c4cc;
	}

	/* 右：任务量 + 操作 */
	.col-task {
		display: flex;
		align-items: center;
		gap: 20px;
		flex-shrink: 0;
	}
	.task-num {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}
	.task-value {
		font-size: 20px;
		font-weight: 600;
		color: #303133;
		line-height: 1.2;
	}
	.task-label {
		font-size: 12px;
		color: #909399;
	}
	.action-btn {
		font-size: 13px;
		padding: 0;
	}

	/* ===== 空状态 ===== */
	.empty-wrap {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 90px 0;
		background: #fff;
		border: 1px solid #e4e7ed;
		border-radius: 4px;
	}
	.empty-icon {
		font-size: 48px;
		color: #dcdfe6;
		margin-bottom: 12px;
	}
	.empty-text {
		margin: 0 0 4px;
		font-size: 14px;
		color: #909399;
	}
	.empty-sub {
		margin: 0;
		font-size: 12px;
		color: #c0c4cc;
	}

	.box-card-footer {
		.el-button {
			padding: 0px;
		}
	}
</style>
