<template>
	<div class="operation-container">
		<el-scrollbar wrap-class="scrollbar-wrapper" :style="{height: contentHeight+'px'}">
			任务首页666
		</el-scrollbar>
	</div>
</template>
<script>
	import { mapState } from 'vuex'
	export default {
		name: "operationDashboard",
		components: {

		},
		props: {

		},
		computed:{
			...mapState({
				contentHeight: state=>state.global.contentHeight
			}),
		},
		data() {
			return {

			}
		},
		mounted() {

		},
		created() {

		},
		methods: {

		}
	}
</script>
<style scoped="scoped">
	.operation-container {
		width: 100%;
		height: 100%;
		overflow: hidden;

		/* 去掉 el-scrollbar 内部横向滚动条 */
		>>> .el-scrollbar__wrap {
			overflow-x: hidden !important;
		}
		>>> .el-scrollbar__bar.is-horizontal {
			display: none !important;
		}
		>>> .scrollbar-wrapper.is-horizontal {
			display: none;
		}
	}
</style>