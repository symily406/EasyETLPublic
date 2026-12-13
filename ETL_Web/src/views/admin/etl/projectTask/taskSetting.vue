<template>
	<div class="task-setting">
		<el-tabs :tab-position="tabPosition" @tab-click="tabHandleClick">
			<el-tab-pane v-for="(item, index) in tabs" :label="item.label" :name="item.name"></el-tab-pane>
		</el-tabs>
		<basicAttribute ref="basicAttributeRef" :projectTaskInfo="projectTaskInfo" :compare="compare"
			@closeDrawer="closeDrawer" />
		<schedueDrawer ref="schedueRef" :projectTaskInfo="projectTaskInfo" :schedueForm="schedueForm" :compare="compare"
			:failurePolicy="failurePolicy" :isFlow="isFlow" @closeDrawer="closeDrawer" />

		<envAttribute ref="yarnEnvAttributeRef" :evnContent="yarnEvnContent" :evnForm="yarnEvnForm" :taskStep="taskStep"
			:compare="compare" @closeDrawer="closeDrawer" />

		<envAttribute ref="nomadEnvAttributeRef" :evnContent="nomadEvnContent" :evnForm="nomadEvnForm" :taskStep="taskStep"
			:compare="compare" @closeDrawer="closeDrawer" />

		<parameter ref="parameterRef" :taskParameters="taskParameters" :globParameters="globParameters" :compare="compare"
			@closeDrawer="closeDrawer" />

		<flinkTask ref="flinkTaskRef" :projectTaskInfo="projectTaskInfo" :schedueForm="schedueForm" :compare="compare"
			:failurePolicy="failurePolicy" :taskFlink="taskFlink" :savepoints="savepoints" :isFlow="isFlow"
			@closeDrawer="closeDrawer" @clearSchedue="clearSchedue" />
	</div>
</template>

<script>
	import basicAttribute from './module/basicAttribute.vue';
	import envAttribute from './module/envAttribute.vue';
	import schedueDrawer from './module/schedueDrawer.vue';
	import parameter from './module/parameter.vue';
	import flinkTask from './module/flinkTask.vue';
	export default {
		name: 'dataxTask',
		components: {
			basicAttribute,
			envAttribute,
			schedueDrawer,
			parameter,
			flinkTask
		},
		props: {
			yarnEvnContent: {
				type: String,
				default: ''
			},
			yarnEvnForm: {
				type: Object,
				default: () => {}
			},
			nomadEvnContent: {
				type: String,
				default: ''
			},
			nomadEvnForm: {
				type: Object,
				default: () => {}
			},
			schedueForm: {
				type: Object,
				default: () => {}
			},
			taskStep: {
				type: Number,
				default: 0
			},
			taskParameters: {
				type: Array,
				default: () => []
			},
			globParameters: {
				type: Array,
				default: () => []
			},
			taskFlink: {
				type: Object,
				default: () => ({})
			},
			savepoints: {
				type: Array,
				default: () => []
			},
			isFlow: {
				type: Boolean,
				default: false
			},
			failurePolicy: {
				type: Array,
				default: () => []
			},
			projectTaskInfo: {
				type: Object,
				default: () => {}
			},
			compare: {
				type: Boolean,
				default: false
			},
			backup: {
				type: Boolean,
				default: false
			},
			isEnableCluster: {
				type: Number,
				default: 0
			}
		},
		mixins: [],
		data() {
			return {
				tabPosition: 'right',
				allTabs: [{
					"label": "基础属性",
					"desc": "基础属性",
					"name": "1",
					"ref": "basicAttributeRef",
					"id": 1
				}, {
					"label": "调度属性",
					"desc": "调度属性",
					"name": "2",
					"ref": "schedueRef",
					"id": 2
				}, {
					"label": "任务配置",
					"desc": "flink任务配置",
					"name": "5",
					"ref": "flinkTaskRef",
					"id": 5
				}, {
					"label": "环境参数",
					"desc": "yarn环境参数",
					"name": "3",
					"ref": "yarnEnvAttributeRef",
					"id": 3
				}, {
					"label": "环境参数",
					"desc": "nomad环境参数",
					"name": "6",
					"ref": "nomadEnvAttributeRef",
					"id": 6
				}, {
					"label": "任务参数",
					"desc": "任务参数",
					"name": "4",
					"ref": "parameterRef",
					"id": 4
				}],
				tabs: []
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

		},
		//更新前状态
		beforeUpdate() {

		},
		//更新完成状态
		updated() {

		},
		//销毁前状态
		beforeDestroy() {

		},
		//销毁完成状态
		destroyed() {

		},
		methods: {
			tabHandleClick(tab, event) {
				const tabItem = this.tabs.find(item => item.id == tab.name);
				this.$refs[tabItem.ref].drawer = true;
			},
			setYarnTabs() {
				let ids = [1, 2, 3, 4];
				let tabs = [];
				ids.forEach(item => {
					tabs.push(this.allTabs.find(v => v.id === item));
				})
				this.tabs = tabs;
			},
			setNomadTabs() {
				let ids = [1, 2, 6, 4];
				let tabs = [];
				ids.forEach(item => {
					tabs.push(this.allTabs.find(v => v.id === item));
				})
				this.tabs = tabs;
			},
			setTabs(ids) {
				let tabs = [];
				ids.forEach(item => {
					tabs.push(this.allTabs.find(v => v.id === item));
				})
				this.tabs = tabs;
			},
			removeEvnTab(id) {
				let newTabs = [];
				this.allTabs.forEach(item => {
					if (item.id != id) {
						newTabs.push(item);
					}
				});
				return newTabs;
			},
			initBackup() {
				this.$refs['basicAttributeRef'].initBackup();
			},
			closeDrawer() {
				this.$emit("closeDrawer");
			},
			clearSchedue() {
				this.$emit("clearSchedue");
			},
		}
	}
</script>
<style scoped="scoped">

</style>