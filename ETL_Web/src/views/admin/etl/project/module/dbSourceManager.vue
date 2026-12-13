<template>
	<el-dialog :title="dialogTitle" :visible.sync="dialogVisible" :close-on-click-modal="false" :width="dialogWidth"
		@opened="openWin" @close="closeWin" :top="dialogTop" append-to-body>
		<projectDbSource ref="projectDbSourceRef" :projectId="projectId"></projectDbSource>
		<span slot="footer" class="dialog-footer">
			<el-button size="small" @click="closeWin">关 闭</el-button>
		</span>
	</el-dialog>
</template>
<script>
	import {
		dialogMixin
	} from "@/mixins/mixins";
	import projectDbSource from '../../projectDbSource'
	export default {
		name: 'dbSourceManager',
		components: {
			projectDbSource
		},
		props: {
			projectId: {
				type: String,
				default: undefined
			}
		},
		mixins: [dialogMixin],
		data() {
			return {

			}
		},
		methods: {
			openWin() {
				this.$refs['projectDbSourceRef'].tableHeight = this.dialogHeight;
				this.$nextTick(() => {
					this.$refs['projectDbSourceRef'].searchPage();
				})
			},
			closeWin() {
				this.dialogVisible = false;
			},
		}
	}
</script>
<style scoped="scoped">
</style>