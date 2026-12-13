<template>
	<div class="log-content-wrap">
		<div class="log-content-container scrollable-container tleft f12"
			:style="{height:(logContainerHeight)+'px',paddingLeft:'5px'}" id="logContainer" ref="logContainerRef"
			@scroll.passive="handleScroll">
			<p v-for="item in logInfo" :key="item.logId" style="white-space: pre-wrap;">
				<span v-if="item.status==0
					||item.status==1
					||item.status==2
					||item.status==10
					||item.status==100
					||item.status==20
					||item.status==1000
					||item.status==1001
					||item.status==1002
					||item.status==1003
					"><span class="cgreen">[{{item.addTime}}]</span>&nbsp;&nbsp;&lt;info&gt;&nbsp;&nbsp;{{item.logContent}}
					<span v-if="item.status==0&&isFlow==false&&isFlink==false"><a href="javascript:void(0)"
							@click="nomadCallBack(item.jobId)"><span class="cgreen">[日志详情]</span></a></span>
				</span>
				<span v-if="item.status==30||item.status==40"
					class="cyellow">[{{item.addTime}}]&nbsp;&nbsp;&lt;info&gt;&nbsp;&nbsp;{{item.logContent}}</span>
				<span v-if="item.status==-1&&isFlow==false&&isFlink==false"
					class="cred">[{{item.addTime}}]&nbsp;&nbsp;&lt;error&gt;&nbsp;&nbsp;{{item.logContent}}
					<a href="javascript:void(0)" @click="showLogInfo(item.jobId)"><span class="cgreen">[查看日志]</span></a>
				</span>

				<span v-if="item.status==0&&isFlow&&item.isEndNode==0&&isFlink==false"><a href="javascript:void(0)"
						@click="showLogInfo(item.jobId)"><span class="cgreen">[查看日志]</span></a></span>
				<span v-if="item.status==10&&isFlow&&item.isEndNode==0"><a href="javascript:void(0)"
						@click="showLogInfo(item.jobId)"><span class="cgreen">[查看日志]</span></a></span>
				<span v-if="item.status==-1&&isFlow&&item.isEndNode==0"><a href="javascript:void(0)"
						@click="showLogInfo(item.jobId)"><span class="cred">[查看日志]</span></a></span>
			</p>
		</div>
		<a v-show="!autoFollow" href="javascript:void(0)" class="log-back-to-bottom" @click="backToBottom">回到最新 ↓</a>
	</div>
</template>
<script>
	export default {
		name: 'logContent',
		components: {

		},
		mixins: [],
		props: {
			logContainerHeight: {
				type: Number,
				default: 0
			},
			logInfo: {
				type: Array,
				default: () => []
			},
			isFlow: {
				type: Boolean,
				default: false
			},
			isFlink: {
				type: Boolean,
				default: false
			},
		},
		watch: {

		},
		computed: {

		},
		data() {
			return {
				//用户上滚查看历史日志后暂停自动跟随, 滚回底部后自动恢复
				autoFollow: true
			}
		},
		beforeCreate() {

		},
		created() {

		},
		beforeMount() {

		},
		mounted() {

		},
		//更新前状态
		beforeUpdate() {

		},
		//更新完成状态
		updated() {
			//新日志渲染完成后, 只有仍处于跟随状态时才滚动到底部
			if (this.autoFollow) {
				this.setScrollToBottom();
			}
		},
		//销毁前状态
		beforeDestroy() {

		},
		//销毁完成状态
		destroyed() {

		},
		methods: {
			/**
			 * 由用户滚动触发: 距底部超过阈值即视为在查看历史日志, 暂停自动跟随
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
			 * 供父组件 log.vue 调用, 用户已上滚时不再强制拉回底部
			 */
			scrollToBottom() {
				if (!this.autoFollow) {
					return;
				}
				this.setScrollToBottom();
			},
			/**
			 * 清空日志开启新一轮运行时重新进入跟随状态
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
			showLogInfo(jobId) {
				this.$emit("showLogInfo", jobId);
			},
			nomadCallBack(jobId) {
				this.$emit("nomadCallBack", jobId);
			}
		}
	}
</script>
<style scoped="scoped">
	/* 不滚动的外层, 让"回到最新"按钮固定在可视区右下角 */
	.log-content-wrap {
		position: relative;
		width: 100%;
	}

	/* 日志容器: 高度由 logContainerHeight 控制, 内容超出时内部滚动 */
	.log-content-container {
		box-sizing: border-box;
		overflow: auto;
		overflow-anchor: none;
	}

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
</style>