<template>
	<div class="nomad-log-drawer">
		<el-drawer :title="title" :visible.sync="innerVisible" :direction="direction" :size="size"
			custom-class="nomad-log-drawer-panel" :close-on-click-modal="false" :modal="true" append-to-body
			@opened="onOpened" @closed="onClosed">
			<div class="nomad-log-drawer__body" v-loading="loading">
				<!-- 任务概要信息 -->
				<el-descriptions :column="3" border size="mini" class="nomad-log-drawer__desc">
					<el-descriptions-item label="任务ID">{{ logInfo.jobId || '-' }}</el-descriptions-item>
					<el-descriptions-item label="分配ID">{{ logInfo.allocId || '-' }}</el-descriptions-item>
					<el-descriptions-item label="运行状态">
						<el-tag :type="statusTagType" size="mini" effect="dark">{{ statusText }}</el-tag>
					</el-descriptions-item>
				</el-descriptions>

				<!-- 工具栏 -->
				<div class="nomad-log-drawer__toolbar">
					<el-button type="primary" size="mini" plain icon="el-icon-refresh" @click="fetchLog"
						:loading="loading">刷新</el-button>
					<el-button type="success" size="mini" plain icon="el-icon-document-copy" @click="copyCurrentLog">
						复制{{ currentTabLabel }}
					</el-button>
					<el-button type="warning" size="mini" plain icon="el-icon-download" @click="downloadLog">
						下载
					</el-button>
					<!-- <el-checkbox v-model="autoRefresh" size="mini" class="nomad-log-drawer__auto">
						自动刷新({{ refreshInterval / 1000 }}秒)
					</el-checkbox> -->
					<span class="nomad-log-drawer__count">
						{{ currentTabLabel }}: {{ currentLines.length }} 行 / {{ currentContent.length }} 字符
					</span>
				</div>

				<!-- 日志内容 -->
				<el-tabs v-model="activeTab" type="card" class="nomad-log-drawer__tabs">
					<el-tab-pane name="stdout">
						<span slot="label">
							标准输出
							<el-badge :value="lineCount(stdoutContent)" :max="99" type="info"
								:hidden="!lineCount(stdoutContent)" />
						</span>
					</el-tab-pane>
					<el-tab-pane name="stderr">
						<span slot="label">
							错误输出
							<el-badge :value="lineCount(stderrContent)" :max="99" type="warning"
								:hidden="!lineCount(stderrContent)" />
						</span>
					</el-tab-pane>
				</el-tabs>

				<div class="nomad-log-drawer__console scrollable-container f12" ref="consoleBoxRef">
					<el-empty v-if="!currentContent" :description="emptyText" :image-size="80" />
					<p v-else v-for="(line, index) in currentLines" :key="index"
						:class="['nomad-log-drawer__line', { 'is-error': isErrorLine(line) }]">
						<span class="nomad-log-drawer__line-no">{{ index + 1 }}</span>
						<span class="nomad-log-drawer__line-text">{{ line }}</span>
					</p>
				</div>
			</div>
		</el-drawer>
	</div>
</template>

<script>
	/**
	 * Nomad 任务日志抽屉
	 *
	 * 数据来源: GET /system/admin/etl/runTaskJobLog/logs/{jobId}
	 * 返回结构:
	 * {
	 *   "code": 20000, "succed": true, "message": "成功",
	 *   "data": { "jobId": "", "allocId": "", "clientStatus": "complete", "stdout": "", "stderr": "" }
	 * }
	 *
	 * 使用方式(入口):
	 *   1. 父组件引入: import nomadLogDrawer from "./module/nomadLogDrawer";
	 *   2. 模板中挂载: <nomadLogDrawer ref="nomadLogDrawerRef" />
	 *   3. 触发打开:   this.$refs.nomadLogDrawerRef.showLog(jobId);
	 *
	 * 也可通过 visible.sync 属性由父组件控制显隐。
	 */
	export default {
		name: 'nomadLogDrawer',
		components: {},
		props: {
			// 任务ID(也可通过 showLog(jobId) 传入)
			jobId: {
				type: [String, Number],
				default: ''
			},
			// 抽屉是否可见(支持 .sync 双向绑定)
			visible: {
				type: Boolean,
				default: false
			},
			title: {
				type: String,
				default: '任务运行日志'
			},
			size: {
				type: String,
				default: '60%'
			},
			direction: {
				type: String,
				default: 'rtl'
			},
			// 自动刷新间隔(毫秒)
			refreshInterval: {
				type: Number,
				default: 3000
			}
		},
		data() {
			return {
				innerVisible: this.visible,
				loading: false,
				autoRefresh: false,
				activeTab: 'stdout',
				intervalId: null,
				logInfo: {
					jobId: '',
					allocId: '',
					clientStatus: '',
					stdout: '',
					stderr: ''
				}
			}
		},
		computed: {
			stdoutContent() {
				return this.logInfo.stdout || '';
			},
			stderrContent() {
				return this.logInfo.stderr || '';
			},
			currentContent() {
				return this.activeTab === 'stderr' ? this.stderrContent : this.stdoutContent;
			},
			currentLines() {
				if (!this.currentContent) {
					return [];
				}
				return this.currentContent.split('\n');
			},
			currentTabLabel() {
				return this.activeTab === 'stderr' ? '错误输出' : '标准输出';
			},
			statusText() {
				return this.logInfo.clientStatus || '-';
			},
			/**
			 * 状态标签颜色: complete 绿、running 蓝、failed 红、pending 灰
			 */
			statusTagType() {
				switch ((this.logInfo.clientStatus || '').toLowerCase()) {
					case 'complete':
						return 'success';
					case 'running':
						return '';
					case 'failed':
						return 'danger';
					case 'pending':
						return 'info';
					default:
						return 'info';
				}
			},
			emptyText() {
				return this.loading ? '正在加载...' : '暂无日志内容';
			}
		},
		watch: {
			visible(val) {
				this.innerVisible = val;
				if (val) {
					this.fetchLog();
				}
			},
			innerVisible(val) {
				this.$emit('update:visible', val);
				if (!val) {
					this.stopAutoRefresh();
				}
			},
			autoRefresh(val) {
				if (val) {
					this.startAutoRefresh();
				} else {
					this.stopAutoRefresh();
				}
			}
		},
		mounted() {
			this.innerVisible = this.visible;
		},
		beforeDestroy() {
			this.stopAutoRefresh();
		},
		methods: {
			/**
			 * 【入口方法】父组件通过 ref 调用，打开抽屉并加载日志
			 * @param {String|Number} jobId 任务ID
			 */
			showLog(jobId) {
				if (jobId !== undefined && jobId !== null && jobId !== '') {
					this.logInfo.jobId = String(jobId);
				}
				this.innerVisible = true;
				this.fetchLog();
			},
			/**
			 * 关闭抽屉
			 */
			closeDrawer() {
				this.innerVisible = false;
			},
			onOpened() {
				this.$nextTick(() => {
					this.scrollToBottom();
				});
			},
			onClosed() {
				this.stopAutoRefresh();
				this.activeTab = 'stdout';
				this.autoRefresh = false;
			},
			/**
			 * 请求日志接口
			 */
			fetchLog() {
				const jobId = this.logInfo.jobId || this.jobId;
				if (!jobId) {
					this.$message.warning('缺少任务ID, 无法获取日志');
					return;
				}
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/etl/runTaskJobLog/logs/" + jobId)
					.then(res => {
						this.loading = false;
						const data = (res && res.data) || {};
						this.logInfo = {
							jobId: data.jobId || String(jobId),
							allocId: data.allocId || '',
							clientStatus: data.clientStatus || '',
							stdout: data.stdout || '',
							stderr: data.stderr || ''
						};
						this.$nextTick(() => {
							this.scrollToBottom();
						});
					}).catch(err => {
						this.loading = false;
						this.logInfo = {
							jobId: String(jobId),
							allocId: '',
							clientStatus: '',
							stdout: '',
							stderr: ''
						};
					});
			},
			/**
			 * 复制当前页签的日志
			 */
			copyCurrentLog() {
				if (!this.currentContent) {
					this.$message.warning('当前没有可复制的内容');
					return;
				}
				this.$copyText(this.currentContent).then(() => {
					this.$message.success('已成功复制到剪切板');
				}).catch(() => {
					this.$message.error('复制失败');
				});
			},
			/**
			 * 下载当前页签的日志为文本文件
			 */
			downloadLog() {
				if (!this.currentContent) {
					this.$message.warning('当前没有可下载的内容');
					return;
				}
				const blob = new Blob([this.currentContent], { type: 'text/plain;charset=utf-8' });
				const url = URL.createObjectURL(blob);
				const link = document.createElement('a');
				link.href = url;
				link.download = (this.logInfo.jobId || 'task') + '-' + this.activeTab + '.log';
				document.body.appendChild(link);
				link.click();
				document.body.removeChild(link);
				URL.revokeObjectURL(url);
			},
			/**
			 * 统计行数
			 */
			lineCount(content) {
				if (!content) {
					return 0;
				}
				return content.split('\n').length;
			},
			/**
			 * 判断是否为错误行(用于高亮)
			 */
			isErrorLine(line) {
				if (!line) {
					return false;
				}
				return /ERROR|Exception|Caused by|FATAL/i.test(line);
			},
			/**
			 * 滚动到底部
			 */
			scrollToBottom() {
				const dom = this.$refs.consoleBoxRef;
				if (dom) {
					dom.scrollTop = dom.scrollHeight;
				}
			},
			startAutoRefresh() {
				this.stopAutoRefresh();
				this.intervalId = setInterval(() => {
					this.fetchLog();
				}, this.refreshInterval);
			},
			stopAutoRefresh() {
				if (this.intervalId) {
					clearInterval(this.intervalId);
					this.intervalId = null;
				}
			},
			getContentPath() {
				return this.$app.global.etlPath;
			}
		}
	}
</script>

<style scoped="scoped">
	.nomad-log-drawer__body {
		display: flex;
		flex-direction: column;
		flex: 1;
		min-height: 0;
		overflow: hidden;
	}

	.nomad-log-drawer__desc {
		flex: none;
		margin-bottom: 10px;
	}

	.nomad-log-drawer__toolbar {
		display: flex;
		align-items: center;
		flex: none;
		flex-wrap: wrap;
		gap: 8px;
		margin-bottom: 8px;
		padding-left: 8px;
	}

	.nomad-log-drawer__auto {
		margin-left: 4px;
	}

	.nomad-log-drawer__count {
		margin-left: auto;
		color: #909399;
		font-size: 12px;
	}

	.nomad-log-drawer__tabs {
		flex: none;
	}

	::v-deep .el-tabs__header {
		margin-bottom: 0;
	}

	/* 控制台自适应: 自动占满抽屉剩余高度, 内容超出时内部滚动 */
	.nomad-log-drawer__console {
		flex: 1 1 auto;
		min-height: 0;
		height: auto;
		overflow: auto;
		background-color: #1e1e1e;
		padding: 8px 0;
		color: #dcdcdc;
		font-family: Consolas, Monaco, "Courier New", monospace;
	}

	.nomad-log-drawer__line {
		display: flex;
		margin: 0;
		padding: 0 10px;
		white-space: pre-wrap;
		word-break: break-all;
		line-height: 18px;
	}

	.nomad-log-drawer__line:hover {
		background-color: #2a2a2a;
	}

	.nomad-log-drawer__line-no {
		flex: 0 0 48px;
		color: #636366;
		text-align: right;
		margin-right: 12px;
		user-select: none;
	}

	.nomad-log-drawer__line-text {
		flex: 1;
	}

	.nomad-log-drawer__line.is-error .nomad-log-drawer__line-text {
		color: #ff6b6b;
	}
</style>

<style>
	.el-drawer.nomad-log-drawer-panel .el-drawer__body {
		display: flex;
		flex-direction: column;
		overflow: hidden;
	}
</style>
