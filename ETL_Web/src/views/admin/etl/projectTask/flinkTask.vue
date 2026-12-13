<template>
	<div class="taks-main-container" ref="sqlTaskContainerRef">
		<splitpanes class="default-theme" horizontal @resize="onResize">
			<pane :size="topSize" :min-size="minSize" id="paneTop">
				<table border="0" width="100%" cellspacing="0" callpadding="0">
					<tr>
						<td valign="top">
							<div class="task-run">
								<table border="0" cellspacing="0" callpadding="0" width="100%">
									<tr>
										<td width="20">&nbsp;</td>
										<td>
											<table border="0" cellspacing="0" callpadding="0" v-if="compare == false">
												<tr>
													<td width="50"><el-button type="text" icon="el-icon-video-play"
															:loading="runLoading" class="button-padding-none"
															:disabled="isRun == 1 ? true : false"
															@click="sqlRun">运行</el-button></td>
													<td width="20">&nbsp;&nbsp;</td>
													<td width="50"><el-button type="text" icon="el-icon-video-pause"
															:loading="stopLoading" class="button-padding-none"
															:disabled="isRun == 1 ? false : true"
															@click="sqlStop">停止</el-button></td>
													<td width="20">&nbsp;&nbsp;</td>
													<td width="50"><el-button type="text"
															:icon="formatLoading ? 'el-icon-loading' : 'el-icon-menu'"
															class="button-padding-none" @click="sqlFormat"
															:disabled="isRun == 1 ? true : false">
															格式化</el-button></td>
													<td width="20">&nbsp;&nbsp;</td>
													<td width="50"><el-button type="text" icon="fa fa-save"
															:loading="saveLoading" class="button-padding-none"
															@click="taskSubmit(50)"
															:disabled="isRun == 1 ? true : false">
															保存</el-button></td>
													<td width="20">&nbsp;&nbsp;</td>
													<td width="50"><el-button type="text" icon="el-icon-upload2"
															:loading="submitLoading" class="button-padding-none"
															:disabled="isRun == 1 ? true : false"
															@click="submitJob">提交</el-button>
													</td>
												</tr>
											</table>
										</td>
										<td>&nbsp;</td>
										<td></td>
										<td width="80" align="right">数据源：</td>
										<td width="200">
											<el-select v-model="form.dbSourceId" placeholder="请选择数据源" size="small"
												filterable :disabled="taskStep == 50 ? true : false"
												class="max-width-100-ratio" @change="dbTableHandleChange">
												<el-option v-for="item in dbSources" :key="item.dbSourceId"
													:label="item.label" :value="item.dbSourceId">
												</el-option>
											</el-select>
										</td>
										<td width="30">&nbsp;&nbsp;</td>
									</tr>
								</table>

							</div>
						</td>
					</tr>
					<tr>
						<td>
							<table border="0" width="100%" cellspacing="0" callpadding="0">
								<tr>
									<td valign="top">
										<div class="task-run-container" :style="{ height: (topHeight - 55) + 'px' }">
											<codeEditor ref="codeEditorRef" :style="{ height: (topHeight - 55) + 'px' }"
												:readOnly="isRun == 1" @change="codeChange" v-model="sqlCode"
												language="sql">
											</codeEditor>
											<div class="task-run-mask task-run-position" v-if="isRun == 1"></div>
											<div class="task-run-text task-run-position" v-if="isRun == 1"> <i
													class="el-icon-loading"></i>
												正在运行
											</div>
										</div>
									</td>
									<td width="40" valign="top" :style="{ height: (topHeight - 20) + 'px' }">
										<taskSetting ref="taskSettingRef" :compare="compare" :backup="backup"
											:yarnEvnForm="yarnEvnForm" :nomadEvnForm="nomadEvnForm"
											:schedueForm="schedueForm" :projectTaskInfo="projectTaskInfo"
											:taskStep="taskStep" :failurePolicy="failurePolicy"
											:taskParameters="taskParameters" :yarnEvnContent="yarnEvnContent"
											:nomadEvnContent="nomadEvnContent" :globParameters="globParameters"
											:taskFlink="taskFlink" :savepoints="savepoints" :isFlow="isFlow"
											:isEnableCluster="isEnableCluster" @closeDrawer="closeDrawer"
											@clearSchedue="clearSchedue" />
									</td>
								</tr>
							</table>
						</td>
					</tr>
				</table>
			</pane>
			<pane :size="bottomSize" :min-size="minSize" id="paneBottom">
				<log ref="logRef" @logCloseCallBack="logCloseCallBack" @jobRunCallBack="jobRunCallBack"
					:headerHeight="35" :bottomHeight="bottomHeight" :isFlink="isFlink" :jobId="jobId" />
			</pane>
		</splitpanes>

		<runCode ref="runCodeRef" dialogTitle="任务" dialogWidth="80%" dialogHeight="600px"
			:dialogTop="this.$store.state.global.dialogTop" @runCodeCallBack="runCodeCallBack" />
		<submitFrom ref="submitFromRef" dialogTitle="任务提交" dialogWidth="300px" dialogHeight="100px"
			:dialogTop="this.$store.state.global.dialogTop" @callBack="submitCallBack"></submitFrom>
	</div>
</template>
<script>
	import {
		Splitpanes,
		Pane
	} from 'splitpanes'
	import 'splitpanes/dist/splitpanes.css'
	import {
		taskForm,
		splitPane
	} from "@/mixins/mixins";
	import codeEditor from "@/components/monaco/monaco.vue";
	import {
		format
	} from "sql-formatter";
	import log from "./module/log"
	import runCode from "./module/runCode.vue";
	import taskSetting from './taskSetting';
	import submitFrom from "./module/submitFrom";
	export default {
		name: "flinkTask",
		components: {
			codeEditor,
			runCode,
			log,
			taskSetting,
			submitFrom,
			Splitpanes,
			Pane
		},
		props: {

		},
		mixins: [taskForm, splitPane],
		data() {
			return {
				taskStep: 0,
				rules: {},
				showLogContainer: false,
				stopLoading: false,
				jobId: undefined,
				logTableHeight: 0,
				dbSources: [],
				isRun: 0,
				sqlCode: '',
				isDisabled: false,
				dbType: '',
				compare: false,
				backup: false,
				reloadTime: undefined,
				taskStatus: undefined,
				isFlink: true,
				form: {
					taskId: '',
					dbSourceId: '',
					scriptContent: '',
					projectId: ''
				},
				projectTaskInfo: {}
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
			this.initContentHeight();
			this.init();
			window.addEventListener('resize', this.initContentHeight);
		},
		//更新前状态
		beforeUpdate() {

		},
		//更新完成状态
		updated() {

		},
		//销毁前状态
		beforeDestroy() {
			window.removeEventListener('resize', this.initContentHeight);
		},
		//销毁完成状态
		destroyed() {

		},
		watch: {
			$route: 'handleRoute',
			taskId(newVal, oldVal) {

			}
		},
		methods: {
			handleRoute(route) {
				if (this.$route.query.reloadTime) {
					this.init();
				}
			},
			init() {
				let that = this;
				this.compare = this.$route.query.compare == 'true' ? true : false;
				this.backup = this.$route.query.backup == 'true' ? true : false;
				this.taskId = this.$route.query.taskId;
				this.projectId = this.$route.query.projectId;
				this.projectWorkSpaceLayerRelId = this.$route.query.projectWorkSpaceLayerRelId;
				this.projectWorkSpaceId = this.$route.query.projectWorkSpaceId;
				this.workSpaceType = this.$route.query.workSpaceType;
				this.setLogActiveTab();
				this.initTask();
				this.queryTaskParameters({
					"backup": this.backup,
					"taskId": this.taskId
				}, function(res) {

				}, function(err) {

				});
				this.queryTaskEvn({
					"taskId": this.taskId,
					"backup": this.backup
				}, function(res) {

				}, function(err) {

				});
				this.initBackup();
				this.initSavepointById();
				if (!this.compare) {
					this.queryRunnerJob(this.taskId, function(res) {
						that.taskStatus = res.status;
						if (
							that.taskStatus == that.$TaskStatus.Enum.TO_BE_ALLOCATED ||
							that.taskStatus == that.$TaskStatus.Enum.ACCEPTED ||
							that.taskStatus == that.$TaskStatus.Enum.TO_BE_EXECUTED ||
							that.taskStatus == that.$TaskStatus.Enum.RUN ||
							that.taskStatus == that.$TaskStatus.Enum.TO_BE_START
						) {
							that.isRun = 1;
						}
						that.jobId = res.jobId
						that.openLog(that.taskId, that.$ExecuteTaskType.Enum.FLINK_SQL);
						that.$refs['logRef'].jobId = res.jobId;
						that.$refs['logRef'].initTaskJob(undefined);
					});
				}
			},
			initTask() {
				let that = this;
				this.loading = true;
				let url = "/admin/etl/projectTask/getById";
				if (this.backup) {
					url = "/admin/etl/projectTaskBackup/getById";
				}
				this.$ajax.get(this.getContentPath() + url, {
					"taskId": this.taskId
				}).then(
					res => {
						if (res.data) {
							this.projectTaskInfo = res.data;
							this.taskStep = res.data.taskStep;
							this.taskFolderId = res.data.taskFolderId;
							this.form.dbSourceId = res.data.dbSourceId;
							this.dbSourceId = res.data.dbSourceId;
							this.isEnableCluster = res.data.isEnableCluster;
							this.$refs['taskSettingRef'].setTabs([1, 5, 4]);
							this.isDisabled = true;
						}
						this.loading = false;
						this.initDbSource();
						this.initTaskScript();
					}).catch(err => {
					this.loading = false;
				});
				this.queryTaskSchedue({
					"taskId": this.taskId,
					"backup": this.backups
				}, function(schedue) {
					that.queryTaskFlink({
						"taskId": that.taskId,
						"backup": that.backup
					}, function(res) {
						if (res.data) {
							that.taskFlink = res.data;
							that.taskFlink.isModify = true;
							that.taskFlink.parallelismType = that.taskFlink.parallelismType.toString();
							that.taskFlink.savepointStrategy = that.taskFlink.savepointStrategy.toString();

							that.taskFlink.flinkStatus = schedue.data.cornStatus.toString();
							that.taskFlink.startDate = schedue.data.startDate;
							that.taskFlink.endDate = schedue.data.endDate;
						}
					}, function(err) {

					});
				}, function(err) {

				});

			},
			initDbSource() {
				if (!this.taskId) {
					return;
				}
				let projectId = this.projectId;
				let workSpaceType = this.workSpaceType;
				this.$ajax.get(this.getContentPath() + "/admin/etl/projectTask/queryProjectDbSource", {
					"projectId": projectId,
					"workSpaceType": workSpaceType
				}).then(
					res => {
						this.dbSources = res.data;
						this.dbTableHandleChange(this.form.dbSourceId);
					}).catch(err => {

				});
			},
			initTaskScript() {
				if (!this.taskId) {
					return;
				}
				let url = "/admin/etl/projectTaskScript/getById";
				if (this.backup) {
					url = "/admin/etl/projectTaskBackup/queryProjectTaskScriptBackupById";
				}
				this.$ajax.get(this.getContentPath() + url, {
					"taskId": this.taskId
				}).then(res => {
					this.form.scriptContent = res.data.scriptContent;
					this.sqlCode = res.data.scriptContent;
				}).catch(err => {

				});
			},
			initSavepointById() {
				if (!this.taskId) {
					return;
				}
				this.$ajax.get(this.getContentPath() + "/admin/etl/projectTaskFlink/getSavepointById", {
					"taskId": this.taskId
				}).then(res => {
					this.savepoints = res.data;
				}).catch(err => {

				});
			},
			dbTableHandleChange(val) {
				this.dbType = "mysql";
				let db = this.dbSources.filter(v => v.dbSourceId == val)[0];
				if (db) {
					this.dbType = db.sourceTypeName;
				}
				this.dbSourceId = val;
			},
			codeChange(code) {
				this.form.scriptContent = code;
				this.parseParameter(code)
			},
			parseParameter(content) {
				let parameters = this.$app.parameterParse(content);
				const uniqueArray = parameters.filter((item, index) => parameters.indexOf(item) === index);
				let oldTaskParameters = this.taskParameters;
				uniqueArray.forEach(key => {
					if (!oldTaskParameters.filter(item => item.paramKey == key)[0]) {
						oldTaskParameters.push({
							taskId: this.taskId,
							projectId: this.projectId,
							projectWorkSpaceLayerRelId: this.projectWorkSpaceLayerRelId,
							projectWorkSpaceId: this.projectWorkSpaceId,
							workSpaceType: this.workSpaceType,
							taskFolderId: this.taskFolderId,
							paramKey: key,
							paramValue: '',
							paramType: 0
						});
					}
				});
				let taskParameters = [];
				uniqueArray.forEach(key => {
					let taskParameter = oldTaskParameters.filter(item => item.paramKey == key)[0];
					if (taskParameter) {
						taskParameters.push(taskParameter);
					}
				});
				this.taskParameters = taskParameters;
			},
			initContentHeight() {
				this.$nextTick(() => {
					this.contentConnerHeight = window.innerHeight;
				});
			},
			sqlFormat() {
				this.sqlCode = format(this.form.scriptContent);
			},
			sqlRun() {
				let runSql = this.form.scriptContent;
				// console.log(runSql);
				if (!runSql) {
					this.$message({
						message: '运行的脚本不能为空',
						type: 'warning'
					});
					return;
				}
				if (!this.dbSourceId) {
					this.$message({
						message: '请选择数据源',
						type: 'warning'
					});
					return;
				}
				this.loading = true;
				let params = {
					"taskId": this.taskId,
					"projectId": this.projectId,
					"projectWorkSpaceLayerRelId": this.projectWorkSpaceLayerRelId,
					"projectWorkSpaceId": this.projectWorkSpaceId,
					"workSpaceType": this.workSpaceType,
					"dbType": this.dbType,
					"dbSourceId": this.dbSourceId
				};
				this.$ajax.post(this.getContentPath() + "/admin/etl/runTaskJob/saveOrUpdate", params).then(
					res => {
						this.loading = false;
						let message = "任务运行成功！";
						if (res.data.isOldRunner) {
							message = "任务正在运行！";
						}
						this.runLoading = true;
						this.$message({
							message: message,
							type: 'success'
						});
						this.runCodeCallBack(res.data.jobId);
					}).catch(err => {
					this.loading = false;
					this.isRun = 0;
				});
			},
			sqlStop() {
				this.$confirm('您确定要停止任务吗?', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.stopLoading = true;
					this.$ajax.get(this.getContentPath() + "/admin/etl/runTaskJob/jobStop", {
						"jobId": this.jobId
					}).then(
						res => {
							this.stopLoading = false;
							this.isRun = 0;
							this.runLoading = false;
						}).catch(err => {
						this.isRun = 0;
					});
				}).catch(() => {
					this.stopLoading = false;
				});
			},
			runCodeCallBack(jobId) {
				this.jobId = jobId;
				this.$refs['logRef'].jobId = jobId;
				this.openLog(this.taskId, this.$ExecuteTaskType.Enum.FLINK_SQL);
			},
			logCloseCallBack() {
				this.closeBottom();
			},
			jobRunCallBack() {
				this.isRun = 0;
				this.runLoading = false;
			},
			submitJob() {
				if (!this.checkTask()) {
					return;
				}
				let taskId = this.taskId;
				if (!taskId) {
					return;
				}
				this.$refs['submitFromRef'].dialogVisible = true;
			},
			submitCallBack(remarks) {
				this.submitLoading = true;
				this.$ajax.post(this.getContentPath() + "/admin/etl/taskJob/submitJob", {
					"taskId": this.taskId,
					"remarks": remarks
				}).then(
					res => {
						this.submitLoading = false;
						this.$message({
							message: '任务提交成功',
							type: 'success'
						});
						this.initBackup();
					}).catch(err => {
					this.submitLoading = false;
				});
			},
			taskSubmit(taskStep) {
				if (!this.dbSourceId) {
					this.$message({
						message: '请选择数据源',
						type: 'warning'
					});
					return;
				}
				let tips = "";
				let checked = true;
				for (let i = 0; i < this.taskParameters.length; i++) {
					let item = this.taskParameters[i];
					if (!item.paramValue) {
						tips = "请配置任务参数:" + item.paramKey + "的值";
						checked = false;
						break;
					}
				}
				if (!checked) {
					this.$message.error(tips);
					return;
				}
				this.saveLoading = true;
				this.schedueForm.cornStatus = this.taskFlink.flinkStatus;
				this.schedueForm.startDate = this.taskFlink.startDate;
				this.schedueForm.endDate = this.taskFlink.endDate;
				this.$ajax.post(this.getContentPath() + "/admin/etl/projectTask/saveTask", {
					taskId: this.taskId,
					cornStatus: this.schedueForm.cornStatus,
					startDate: this.schedueForm.startDate,
					endDate: this.schedueForm.endDate,
					corn: this.schedueForm.corn,
					taskParameters: JSON.stringify(this.taskParameters),
					taskStep: taskStep,
					scriptContent: this.form.scriptContent,
					dbSourceId: this.dbSourceId,
					schedue: JSON.stringify(this.schedueForm),
					taskFlink: JSON.stringify(this.taskFlink),
					yarnEvnContent: this.yarnEvnForm.evnContent,
					nomadEvnContent: this.nomadEvnForm.evnContent
				}).then(
					res => {
						this.$message({
							message: '任务保存成功!',
							type: 'success'
						});
						this.taskStep = taskStep;
						this.saveLoading = false;
					}).catch(err => {
					this.saveLoading = false;
				});
			},
			checkTask() {
				let tips = "";
				let checked = true;
				for (let i = 0; i < this.taskParameters.length; i++) {
					let item = this.taskParameters[i];
					if (!item.paramValue) {
						tips = "请配置任务参数:" + item.paramKey + "的值";
						checked = false;
						break;
					}
				}
				if (!checked) {
					this.$message.error(tips);
					return false;
				}
				return true;
			},
			getContentPath() {
				return this.$app.global.etlPath;
			},
			initBackup() {
				this.$refs['taskSettingRef'].initBackup();
			},
			closeDrawer() {

			}
		}
	}
</script>
<style scoped="scoped"></style>