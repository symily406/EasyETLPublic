<template>
	<div>
		<el-drawer title="调度属性" :visible.sync="drawer" :direction="direction" :modal="true" :size="compare?'50%':'30%'"
			@close="closeDrawer">
			<schedue ref="schedueRef" :schedueForm="schedueForm" :failurePolicy="failurePolicy"
				:isFlow="isFlow" :projectTaskInfo="projectTaskInfo" @closeDrawer="closeDrawer"></schedue>
		</el-drawer>
	</div>
</template>

<script>
	import {
		dialogMixin,
		dicts,
		indexMixin,
	} from "@/mixins/mixins";
	import schedue from './schedue.vue';
	export default {
		name: 'schedueDrawer',
		components: {
			schedue
		},
		props: {
			schedueForm: {
				type: Object,
				default: []
			},
			failurePolicy: {
				type: Array,
				default: []
			},
			isFlow: {
				type: Boolean,
				default: false
			},
			projectTaskInfo: {
				type: Object,
				default: {}
			},
			compare: {
				type: Boolean,
				default: false
			},
		},
		mixins: [dialogMixin, indexMixin, dicts],
		data() {
			return {
				rules: {},
				drawer: false,
				tabPosition: 'right',
				direction: 'rtl'
			}
		},
		methods: {
			closeDrawer() {
				this.$emit("closeDrawer");
			},
		}
	}
</script>

<style>
</style>