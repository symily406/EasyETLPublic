<template>
	<div class="flink-log-panel" ref="panelRef" :style="panelStyle">
		<el-form ref="toolbarRef" :model="form" label-width="80px" size="mini" class="flink-log-toolbar">
			<table width="100%" border="0" cellspacing="0" callpadding="0">
				<tr>
					<td>
						<el-form-item label="日志类型">
							<el-select v-model="form.leval" :disabled="!jobId" @change="handleLevalChange">
								<el-option v-for="item in levalOptions" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
					</td>
					<td>
						<el-form-item label="显示行数">
							<el-select v-model="form.tail" :disabled="!jobId || form.leval != 1"
								@change="handleConditionChange" title="仅运行日志有效">
								<el-option v-for="item in tailOptions" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
					</td>
					<td>
						<el-form-item label="刷新频率">
							<el-select v-model="form.refreshRate" :disabled="!jobId || !form.autoRefresh"
								placeholder="请选择刷新频率">
								<el-option v-for="item in options" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
					</td>
					<td><el-checkbox v-model="form.autoRefresh" :disabled="!jobId">定时刷新</el-checkbox></td>
					<td>
						<el-button type="success" plain size="mini" icon="el-icon-refresh" :disabled="!jobId"
							:loading="loading" @click="reloadLog">刷 新</el-button>
					</td>
					<td>
						<el-button type="info" plain size="mini" icon="el-icon-delete" :disabled="!jobId || !logLines.length"
							@click="clearLog">清 屏</el-button>
					</td>
					<td align="right">
						<span class="flink-log-tip" v-if="!jobId">缺少任务ID, 日志功能不可用</span>
						<span class="flink-log-tip" v-else>{{ logLines.length }} 行{{
							lastRefreshTime ? ('，更新于 ' + lastRefreshTime) : '' }}</span>
					</td>
				</tr>
			</table>
		</el-form>
		<div class="scrollable-container tleft f12 flink-log-container" id="flinkLogContainer"
			ref="logContainerRef" v-loading="loading" @scroll.passive="handleScroll">
			<div class="flink-log-placeholder" v-if="!jobId">缺少任务ID, 无法获取 Flink 日志</div>
			<div class="flink-log-placeholder" v-else-if="!logLines.length">暂无日志内容</div>
			<p v-for="(line, index) in logLines" :key="index"
				:class="['flink-log-line', { 'is-error': isErrorLine(line) }]">
				<span class="flink-log-line-no">{{ index + 1 }}</span>
				<span class="flink-log-line-text">{{ line }}</span>
			</p>
		</div>
		<!-- 仅在定时刷新开启、且用户上滚查看历史日志时出现 -->
		<a v-show="form.autoRefresh && !autoFollow" href="javascript:void(0)" class="log-back-to-bottom"
			@click="backToBottom">回到最新 ↓</a>
	</div>
</template>
<script>
	export default {
		name: 'logFlink',
		components: {

		},
		mixins: [],
		props: {
			logContainerHeight: {
				type: Number,
				default: 0
			},
			jobId: {
				type: String,
				default: undefined
			}
		},
		watch: {
			logContainerHeight(nval, oldval) {
				this.$nextTick(() => {
					this.scrollToBottom();
				});
			},
			jobId(nval, oldval) {
				if (nval) {
					//切换任务后重新跟随最新日志
					this.resetFollow();
					this.initFlinkLog();
					return;
				}
				//没有jobId时清空内容并停止定时刷新
				this.form.autoRefresh = false;
				this.stopInterval();
				this.logLines = [];
				this.autoFollow = true;
			},
			'form.autoRefresh'(nval) {
				if (nval && this.jobId) {
					this.startInterval();
					//开启定时刷新后才启用自动跟随, 并立即定位到最新日志
					this.resetFollow();
				} else {
					this.stopInterval();
				}
			},
			'form.refreshRate'(nval, oldval) {
				if (this.form.autoRefresh && this.jobId) {
					this.startInterval();
				}
			}
		},
		computed: {
			/**
			 * 首次加载时父组件传入的 logContainerHeight 可能为 0,
			 * 此时面板不能用 height:auto(会被内容撑高, 滚动条顶出屏幕),
			 * 兜底取实测高度或视口剩余高度
			 */
			panelStyle() {
				let height = this.panelHeight;
				if (!height || height < 60) {
					let prop = Number(this.logContainerHeight) || 0;
					height = prop > 60 ? prop : 360;
					//兜底时按视口剩余高度封顶, 防止面板被撑到屏幕外
					let panel = this.$refs['panelRef'];
					if (panel && typeof panel.getBoundingClientRect == 'function') {
						let rest = document.documentElement.clientHeight - panel.getBoundingClientRect().top - 6;
						if (rest > 60) {
							height = Math.min(height, rest);
						}
					}
				}
				return {
					height: height + 'px'
				};
			}
		},
		data() {
			return {
				intervalId: null,
				loading: false,
				//用户上滚查看历史日志后暂停自动跟随, 滚回底部自动恢复
				autoFollow: true,
				//面板高度自行实测, 首次加载时父组件的logContainerHeight可能还是0
				panelHeight: 0,
				paneEl: null,
				resizeObserver: null,
				logLines: [],
				lastRefreshTime: '',
				levalOptions: [{
					value: 1,
					label: '运行日志'
				}, {
					value: 2,
					label: '错误信息'
				}],
				//tail仅在leval=1(运行日志)时有效, -1表示全量
				tailOptions: [{
					value: -1,
					label: '全量'
				}, {
					value: 50,
					label: '50行'
				}, {
					value: 100,
					label: '100行'
				}, {
					value: 500,
					label: '500行'
				}, {
					value: 1000,
					label: '1000行'
				}],
				options: [{
					value: 1,
					label: '1秒'
				}, {
					value: 5,
					label: '5秒'
				}, {
					value: 10,
					label: '10秒'
				}, {
					value: 15,
					label: '15秒'
				}],
				form: {
					autoRefresh: false,
					refreshRate: 5,
					leval: 1,
					tail: 50
				}
			}
		},
		//组件实例刚被创建,el和data并未初始化
		beforeCreate() {

		},
		//组件实例创建完成,完成了data数据的初始化,el没有
		created() {

		},
		//完成了el和data 初始化
		beforeMount() {

		},
		//完成挂载
		mounted() {
			this.bindResize();
			this.updatePanelHeight();
			if (this.jobId) {
				this.initFlinkLog();
			}
		},
		//更新前状态
		beforeUpdate() {

		},
		//更新完成状态
		updated() {

		},
		//销毁前状态
		beforeDestroy() {
			this.stopInterval();
			this.unbindResize();
		},
		//销毁完成状态
		destroyed() {

		},
		methods: {
			/**
			 * 监听所在 pane 的尺寸变化(拖动分隔条/tab切换显示/窗口缩放),
			 * 自行实测面板高度, 不依赖父组件首次加载时可能为 0 的 logContainerHeight
			 */
			bindResize() {
				let panel = this.$refs['panelRef'];
				if (!panel) {
					return;
				}
				let pane = typeof panel.closest == 'function' ? panel.closest('.splitpanes__pane') : null;
				this.paneEl = pane ? pane : panel.parentElement;
				if (typeof ResizeObserver !== 'undefined') {
					this.resizeObserver = new ResizeObserver(() => {
						this.updatePanelHeight();
					});
					//pane尺寸变化(拖动分隔条)与面板自身从隐藏变可见时都需要重新实测
					this.resizeObserver.observe(panel);
					if (this.paneEl) {
						this.resizeObserver.observe(this.paneEl);
					}
					return;
				}
				window.addEventListener('resize', this.updatePanelHeight);
			},
			unbindResize() {
				if (this.resizeObserver) {
					this.resizeObserver.disconnect();
					this.resizeObserver = null;
				}
				window.removeEventListener('resize', this.updatePanelHeight);
			},
			updatePanelHeight() {
				let panel = this.$refs['panelRef'];
				if (!panel) {
					return;
				}
				let clientHeight = document.documentElement.clientHeight;
				let pane = this.paneEl || panel.parentElement;
				let panelRect = panel.getBoundingClientRect();
				//v-show隐藏时坐标全为0, 结果不可靠, 保持上次高度
				if (panelRect.width <= 0 || panelRect.height <= 0) {
					return;
				}
				let paneRect = pane ? pane.getBoundingClientRect() : null;
				//面板可用高度 = pane底部与视口底部的较小值 - 面板顶部
				let visibleBottom = paneRect ? Math.min(paneRect.bottom, clientHeight) : clientHeight;
				let height = Math.floor(visibleBottom - panelRect.top - 6);
				if (height < 60) {
					return;
				}
				if (Math.abs(height - this.panelHeight) <= 1) {
					return;
				}
				this.panelHeight = height;
				this.$nextTick(() => {
					this.scrollToBottom();
				});
			},
			handleLevalChange() {
				this.handleConditionChange();
			},
			handleConditionChange() {
				if (this.jobId) {
					this.initFlinkLog();
				}
			},
			reloadLog() {
				this.initFlinkLog();
			},
			clearLog() {
				this.logLines = [];
				this.lastRefreshTime = '';
				this.resetFollow();
			},
			startInterval() {
				this.stopInterval();
				if (!this.jobId) {
					return;
				}
				let that = this;
				this.intervalId = setInterval(function() {
					that.initFlinkLog();
				}, this.form.refreshRate * 1000);
			},
			stopInterval() {
				if (this.intervalId) {
					clearInterval(this.intervalId);
					this.intervalId = null;
				}
			},
			initFlinkLog() {
				if (!this.jobId) {
					this.logLines = [];
					return;
				}
				//上一次请求未结束不再重复发起
				if (this.loading) {
					return;
				}
				let param = {
					"jobId": this.jobId,
					"leval": this.form.leval
				};
				if (this.form.leval == 1) {
					param.tail = this.form.tail;
				}
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/etl/runTaskJobLog/queryFlinkLogInfo", param)
					.then(res => {
						this.loading = false;
						this.logLines = this.toLines(res.data);
						this.lastRefreshTime = this.$moment().format('HH:mm:ss');
						this.$nextTick(() => {
							this.scrollToBottom();
						});
					}).catch(err => {
						this.loading = false;
					});
			},
			toLines(data) {
				if (data === null || data === undefined || data === '') {
					return [];
				}
				let lines = [];
				this.pushLines(lines, data);
				return lines;
			},
			pushLines(lines, item) {
				if (item === null || item === undefined) {
					return;
				}
				if (typeof item == 'string' || typeof item == 'number' || typeof item == 'boolean') {
					lines.push(String(item));
					return;
				}
				if (Array.isArray(item)) {
					item.forEach(v => {
						this.pushLines(lines, v);
					});
					return;
				}
				let text = this.pickText(item);
				let time = this.pickTime(item);
				if (text === null) {
					//无已知字段时按原始JSON展示
					try {
						lines.push(JSON.stringify(item));
					} catch (e) {
						lines.push(String(item));
					}
					return;
				}
				let content = [];
				this.pushLines(content, text);
				content.forEach((v, i) => {
					lines.push(i == 0 && time ? ('[' + time + ']  ' + v) : v);
				});
			},
			pickText(item) {
				let keys = ['line', 'lines', 'log', 'content', 'message', 'msg', 'root-exception',
					'rootException', 'exception', 'stacktrace', 'stack-trace', 'stackTrace', 'trace',
					'reason', 'detail', 'taskName', 'name'
				];
				for (let i = 0; i < keys.length; i++) {
					let value = item[keys[i]];
					if (value !== null && value !== undefined && value !== '') {
						return value;
					}
				}
				return null;
			},
			pickTime(item) {
				let keys = ['timestamp', 'time', 'addTime'];
				for (let i = 0; i < keys.length; i++) {
					let value = item[keys[i]];
					if (value !== null && value !== undefined && value !== '') {
						if (typeof value == 'number' || /^\d+$/.test(String(value))) {
							return this.$moment(Number(value)).format('YYYY-MM-DD HH:mm:ss');
						}
						return String(value);
					}
				}
				return '';
			},
			isErrorLine(line) {
				if (!line) {
					return false;
				}
				return /ERROR|Exception|Caused by|FATAL|\bat\s/i.test(line);
			},
			/**
			 * 由用户滚动触发: 距底部超过阈值视为在查看历史日志, 暂停自动跟随
			 */
			handleScroll(e) {
				let dom = e.target;
				let distance = dom.scrollHeight - dom.scrollTop - dom.clientHeight;
				this.autoFollow = distance <= 20;
			},
			setScrollToBottom() {
				let dom = this.$refs['logContainerRef'];
				if (dom) {
					dom.scrollTop = dom.scrollHeight;
				}
			},
			/**
			 * 定时刷新未开启或用户已上滚时, 不强制把滚动条拉到底部
			 */
			scrollToBottom() {
				if (!this.form.autoRefresh || !this.autoFollow) {
					return;
				}
				this.setScrollToBottom();
			},
			/**
			 * 开启定时刷新/清屏时重新进入跟随状态
			 */
			resetFollow() {
				this.autoFollow = true;
				this.$nextTick(() => {
					this.setScrollToBottom();
				});
			},
			backToBottom() {
				this.resetFollow();
			},
			getContentPath() {
				return this.$app.global.etlPath;
			}
		}
	}
</script>
<style scoped="scoped">
	/* 面板高度由父组件传入, 工具栏固定 + 日志区占满剩余空间, 滚动条始终在可视区内 */
	.flink-log-panel {
		position: relative;
		display: flex;
		flex-direction: column;
		overflow: hidden;
	}

	.flink-log-toolbar {
		flex: none;
	}

	::v-deep .flink-log-toolbar .el-form-item {
		margin-bottom: 4px;
	}

	/* 固定在日志区右下角, 不随内容滚动 */
	.log-back-to-bottom {
		position: absolute;
		right: 24px;
		bottom: 12px;
		z-index: 2;
		padding: 2px 10px;
		font-size: 12px;
		line-height: 20px;
		color: #409eff;
		background: #fff;
		border: 1px solid #dcdfe6;
		border-radius: 12px;
		box-shadow: 0 2px 6px rgba(0, 0, 0, 0.12);
		text-decoration: none;
	}

	.flink-log-container {
		box-sizing: border-box;
		flex: 1 1 auto;
		min-height: 0;
		max-height: 100%;
		overflow: auto;
		overflow-anchor: none;
		background-color: #ffffff;
		color: #303133;
		border: 1px solid #e4e7ed;
		padding: 6px 0;
		font-family: Consolas, Monaco, "Courier New", monospace;
		line-height: 18px;
	}

	.flink-log-placeholder {
		color: #909399;
		padding: 10px;
	}

	.flink-log-tip {
		color: #909399;
		font-size: 12px;
		padding-right: 8px;
		white-space: nowrap;
	}

	.flink-log-line {
		display: flex;
		margin: 0;
		padding: 0 10px;
		white-space: pre-wrap;
		word-break: break-all;
	}

	.flink-log-line:hover {
		background-color: #f5f7fa;
	}

	.flink-log-line-no {
		flex: 0 0 48px;
		color: #909399;
		text-align: right;
		margin-right: 12px;
		user-select: none;
	}

	.flink-log-line-text {
		flex: 1;
	}

	.flink-log-line.is-error .flink-log-line-text {
		color: #d93026;
	}
</style>
