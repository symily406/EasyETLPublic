<template>
	<div>
		<el-drawer title="任务配置" :visible.sync="drawer" :direction="direction" :modal="true"
			:size="compare ? '50%' : '30%'" @close="closeDrawer" @open="openDrawer">
			<el-card class="box-card">
				<div slot="header" class="clearfix">
					<span>任务配置</span>
				</div>
				<div class="form-container tleft">
					<el-form ref="formRef" :model="taskFlink" label-width="120px" :rules="rules">
						<!-- 						<el-form-item label="任务状态" prop="taskName"
							:rules="[{required: true, message: '任务状态', trigger: 'blur'}]">
							<el-switch v-model="taskFlink.cornStatus" active-value="1" inactive-value="0"
								active-color="#13ce66" inactive-color="#ff4949" :disabled="compare">
							</el-switch>
						</el-form-item> -->
						<el-form-item label="生效时间" :rules="[{required: true}]">
							<el-col :span="11">
								<el-date-picker size="small" style="width: 100%;" v-model="taskFlink.startDate"
									:disabled="compare" type="date" placeholder="开时日期" format="yyyy-MM-dd"
									value-format="yyyy-MM-dd">
								</el-date-picker>
							</el-col>
							<el-col class="tcenter" :span="2">-</el-col>
							<el-col :span="11">
								<el-date-picker size="small" style="width: 100%;" v-model="taskFlink.endDate"
									:disabled="compare" type="date" placeholder="结束日期" format="yyyy-MM-dd"
									value-format="yyyy-MM-dd">
								</el-date-picker>
							</el-col>
						</el-form-item>
						<el-form-item label="并行度类型" prop="parallelism"
							:rules="[{ required: true, message: '请输入并行度', trigger: 'blur' }]">
							<el-select v-model="taskFlink.parallelismType" @change="parallelismTypeChange"
								:disabled="compare" placeholder="并行度类型" size="small" class="max-width-100-ratio">
								<el-option v-for="item in parallelismTypes" :key="item.value" :label="item.name"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
						<el-form-item label="并行度" prop="parallelism" :disabled="compare"
							v-if="taskFlink.parallelismType ===$FlinkParallelismType.Enum.APPOINT"
							:rules="[{ required: true, message: '请输入并行度', trigger: 'blur' }]">
							<el-input-number :disabled="compare" v-model="taskFlink.parallelism" :controls="false"
								:min="1" :max="32768" size="small" class="max-width-100-ratio"></el-input-number>
						</el-form-item>
						<el-form-item label="执行方式" prop="executionMethod"
							:rules="[{ required: true, message: '请选择执行方式', trigger: 'blur' }, { min: 1, max: 32, message: '执行方式长度不能超过32个字符' }]">
							<el-select v-model="taskFlink.executionMethod" :disabled="compare||taskFlink.isModify"
								placeholder="执行方式" size="small" class="max-width-100-ratio"
								@change="executionMethodChange">
								<el-option v-for="item in methods" :key="item.value" :label="item.name"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
						<el-form-item label="Savepoint策略" prop="savepointStrategy"
							v-if="taskFlink.executionMethod ==$FlinkMethod.Enum.STREAMING"
							:rules="[{ required: true, message: '请输入Savepoint策略', trigger: 'blur' }, { min: 1, max: 32, message: 'Savepoint策略长度不能超过32个字符' }]">
							<el-select v-model="taskFlink.savepointStrategy" :disabled="compare"
								placeholder="Savepoint策略" size="small" class="max-width-100-ratio"
								@change="savepointStrategyChange">
								<el-option v-for="item in savepointStrategies" :key="item.value" :label="item.name"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
						<el-form-item label="Savepoint路径" prop="savepointPath"
							v-if="taskFlink.executionMethod === $FlinkMethod.Enum.STREAMING&&taskFlink.savepointStrategy==$FlinkSavepointTactics.Enum.SPECIFIED"
							:rules="[{ required: false, message: '请输入Savepoint路径', trigger: 'blur' }]">
							<el-select v-model="taskFlink.savepointPath" placeholder="请选择Savepoint路" clearable
								size="small" class="max-width-100-ratio">
								<el-option v-for="item in savepoints" :key="item.savepointPathId"
									:label="item.savepointPath" :value="item.savepointPathId">
								</el-option>
							</el-select>
						</el-form-item>
					</el-form>
				</div>
			</el-card>
			<schedue v-if="taskFlink.executionMethod === $FlinkMethod.Enum.BATCH" ref="schedueRef"
				:schedueForm="schedueForm" :isFlink="true" :failurePolicy="failurePolicy" :isFlow="isFlow"
				:projectTaskInfo="projectTaskInfo" @closeDrawer="closeDrawer"></schedue>
		</el-drawer>
	</div>
</template>

<script>
	import {
		dialogMixin,
		dicts,
		indexMixin,

	} from "@/mixins/mixins";
	import vcrontab from "vcrontab";
	import schedue from './schedue.vue';

	export default {
		name: 'flinkConfig',
		components: {
			vcrontab,
			schedue
		},
		props: {
			schedueForm: {
				type: Object,
				default: () => ({})
			},
			failurePolicy: {
				type: Array,
				default: () => []
			},
			isFlow: {
				type: Boolean,
				default: false
			},
			projectTaskInfo: {
				type: Object,
				default: () => ({})
			},
			taskFlink: {
				type: Object,
				default: () => ({})
			},
			savepoints: {
				type: Array,
				default: () => []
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
				direction: 'rtl',
				parallelismTypes: [],
				savepointStrategies: [],
				methods: []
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
			savepointStrategyChange(val) {
				this.taskFlink.savepointPath = undefined;
			},
			openDrawer() {
				this.initDicts();
			},
			closeDrawer() {
				this.$emit("closeDrawer");
			},
			initDicts() {
				let that = this;
				this.initDict("FLINK_PARALLELISM", function(res) {
					that.parallelismTypes = res.data;
				}, function() {

				});
				this.initDict("FLINK_METHOD", function(res) {
					that.methods = res.data;
				}, function() {

				});
				this.initDict("FLINK_SAVEPOINT_TACTICS", function(res) {
					that.savepointStrategies = res.data;
				}, function() {

				});

			},
			parallelismTypeChange(val) {
				this.taskFlink.parallelism = 100;
				if (this.taskFlink.parallelismType === this.$FlinkParallelismType.Enum.APPOINT) {
					this.taskFlink.parallelism = 1;
				}
			},
			executionMethodChange(val) {
				this.$emit("clearSchedue");
			},
			getContentPath() {
				return this.$app.global.etlPath;
			},
		}
	}
</script>

<style></style>