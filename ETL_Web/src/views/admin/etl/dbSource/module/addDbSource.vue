<template>
	<el-dialog :title="dialogTitle" :visible.sync="dialogVisible" :destroy-on-close="true" :close-on-click-modal="false"
		:width="dialogWidth" @opened="openWin" @close="closeWin" :top="dialogTop" append-to-body>
		<el-carousel ref="carouselRef" arrow="never" v-loading="loading" :height="dialogHeight+'px'" :loop="false"
			:autoplay="false" indicator-position="none">
			<el-carousel-item>
				<div class="headr-container">
					<el-form :inline="true" :model="queryParams">
						<el-form-item label="">
							<el-input v-model="queryParams.sourceTypeName" placeholder="名称" size="small"
								clearable></el-input>
						</el-form-item>
						<el-form-item label="">
							<el-select v-model="queryParams.sourceType" placeholder="数据源类型" clearable size="small">
								<el-option v-for="item in dbSourceType" :key="item.value" :label="item.name"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>

						<el-form-item>
							<el-button type="primary" size="small" icon="el-icon-search"
								@click="searchPage">查询</el-button>
							<el-button size="small" icon="el-icon-refresh" @click="refreshPage">刷新</el-button>
						</el-form-item>
					</el-form>
				</div>
				<div class="db-source-type-list" :style="{height:(dialogHeight-65)+'px',overflow: 'auto'}">
					<ul>
						<li v-for="(row, index) in dbSourceTypeData" :key="index">
							<a href="javascript:void(0);" @click="editDbSource(row)">
								<el-card :body-style="{ padding: '0px' }">
									<img :src="row.sourceTypeImage" width="100%" />
									<div class="text tcenter">
										{{row.sourceTypeName}}
									</div>
								</el-card>
							</a>
						</li>
					</ul>
				</div>
			</el-carousel-item>
			<el-carousel-item>
				<div :style="{height:(dialogHeight-35)+'px',overflow: 'auto'}">
					<div class="form-container">
						<el-form ref="formRef" :model="form" label-width="180px" :rules="rules">
							<el-form-item label="数据源名称" prop="dbSourceName"
								:rules="[{required: true, message: '请输入数据源名称', trigger: 'blur'},{min:1,max:64,message:'数据源名称长度不能超过64个字符'}]">
								<el-input v-model="form.dbSourceName" placeholder="请输入数据源名称" size="small" maxlength="64"
									clearable></el-input>
							</el-form-item>
							<el-form-item label="描述" prop="description"
								:rules="[{required: false, message: '请输入数据源描述', trigger: 'blur'},{min:1,max:512,message:'描述长度不能超过512个字符'}]">
								<el-input type="textarea" rows="3" v-model="form.description" placeholder="请输入数据源描述"
									size="small" maxlength="512" clearable></el-input>
							</el-form-item>
							<el-form-item label="JDBC_URL" prop="jdbcUrl"
								:rules="[{required: true, message: '请输入JDBC_URL', trigger: 'blur'},{min:1,max:512,message:'JDBC_URL长度不能超过512个字符'}]">
								<el-input rows="3" type="textarea" v-model="form.jdbcUrl" placeholder="请输入JDBC_URL"
									size="small" maxlength="512" clearable></el-input>
							</el-form-item>
							<el-form-item label="驱动" prop="jdbcDrive"
								:rules="[{required: true, message: '请输入驱动', trigger: 'blur'},{min:1,max:64,message:'驱动长度不能超过64个字符'}]">
								<el-input v-model="form.jdbcDrive" placeholder="请输入驱动" size="small" maxlength="64"
									clearable></el-input>
							</el-form-item>
							<el-row v-if="form.isAccount==1||form.isPassword==1">
								<el-col :span="12" v-if="form.isAccount==1"><el-form-item label="用户名" prop="userName"
										:rules="[{required: true, message: '请输入用户名', trigger: 'blur'},{min:1,max:64,message:'用户名长度不能超过64个字符'}]">
										<el-input v-model="form.userName" placeholder="请输入用户名" size="small"
											maxlength="64" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="12" v-if="form.isPassword==1"><el-form-item label="密码" prop="password"
										:rules="[{required: true, message: '请输入密码', trigger: 'blur'},{min:1,max:1024,message:'密码长度不能超过1024个字符'}]">
										<el-input type="password" v-model="form.password" placeholder="请输入密码"
											size="small" maxlength="1024" clearable></el-input>
									</el-form-item></el-col>
							</el-row>
							<el-row v-if="form.sourceType==5">
								<el-col :span="12"><el-form-item label="iceberg.uri" prop="icebergUrl"
										:rules="[{required: true, message: '请输入iceberg.uri', trigger: 'blur'},{min:1,max:64,message:'iceberg.uri长度不能超过64个字符'}]">
										<el-input v-model="form.icebergUrl" placeholder="请输入iceberg.uri" size="small"
											maxlength="64" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="12"><el-form-item label="warehouse" prop="warehouse"
										:rules="[{required: true, message: '请输入warehouse', trigger: 'blur'},{min:1,max:64,message:'warehouse长度不能超过64个字符'}]">
										<el-input v-model="form.warehouse" placeholder="请输入warehouse" size="small"
											maxlength="64" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="12"><el-form-item label="s3.endpoint" prop="s3Endpoint"
										:rules="[{required: true, message: '请输入s3.endpoint', trigger: 'blur'},{min:1,max:64,message:'s3.endpoint长度不能超过64个字符'}]">
										<el-input v-model="form.s3Endpoint" placeholder="请输入s3.endpoint" size="small"
											maxlength="64" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="12"><el-form-item label="s3.region" prop="s3Region"
										:rules="[{required: true, message: '请输入s3.region', trigger: 'blur'},{min:1,max:64,message:'s3.region长度不能超过64个字符'}]">
										<el-input v-model="form.s3Region" placeholder="请输入s3.region" size="small"
											maxlength="64" clearable></el-input> </el-form-item></el-col>
								<el-col :span="12"><el-form-item label="s3.accessKeyId" prop="s3Accesskeyid"
										:rules="[{required: true, message: '请输入s3.accessKeyId', trigger: 'blur'},{min:1,max:64,message:'s3.accessKeyId长度不能超过64个字符'}]">
										<el-input v-model="form.s3Accesskeyid" placeholder="请输入s3.accessKeyId"
											size="small" maxlength="64" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="12"><el-form-item label="s3.secretAccessKey" prop="s3Secretaccesskey"
										:rules="[{required: true, message: '请输入s3.secretAccessKey', trigger: 'blur'},{min:1,max:64,message:'s3.secretAccessKey长度不能超过64个字符'}]">
										<el-input v-model="form.s3Secretaccesskey" placeholder="请输入s3.secretAccessKey"
											size="small" maxlength="64" clearable></el-input>
									</el-form-item></el-col>

							</el-row>
							<el-row v-if="form.isCatalog==1||form.isSchema==1">
								<el-col :span="12" v-if="form.isCatalog==1"><el-form-item label="catalog"
										prop="dbCatalog"
										:rules="[{required: true, message: '请选择catalog', trigger: 'blur'}]">
										<table width="100%" border="0" class="task-table" cellspacing="0"
											callpadding="0">
											<tr>
												<td><el-select v-model="form.dbCatalog" placeholder="catalog" clearable
														size="small" class="max-width-100-ratio" filterable>
														<el-option v-for="item in dbCatalogs" :key="item.catalog"
															:label="item.catalog" :value="item.catalog">
														</el-option>
													</el-select></td>
												<td>
													<el-button type="success" size="small"
														@click="loadDbCatalog('formRef')">载入</el-button>
												</td>
											</tr>
										</table>

									</el-form-item></el-col>
								<el-col :span="12" v-if="form.isSchema==1"><el-form-item label="schema" prop="dbSchema"
										:rules="[{required: true, message: '请选择schema', trigger: 'blur'}]">
										<table width="100%" border="0" class="task-table" cellspacing="0"
											callpadding="0">
											<tr>
												<td>
													<el-select v-model="form.dbSchema" placeholder="schema" clearable
														size="small" class="max-width-100-ratio" filterable>
														<el-option v-for="item in dbSchemas" :key="item.schema"
															:label="item.schema" :value="item.schema">
														</el-option>
													</el-select>
												</td>
												<td>
													<el-button type="success" size="small"
														@click="loadDbSchema('formRef')">载入</el-button>
												</td>
											</tr>
										</table>
									</el-form-item></el-col>
							</el-row>
							<el-row v-if="form.isCollectionMetadata==1">
								<el-col :span="12">
									<el-form-item label="开启采集" prop="dbSourceOpsAction.metadataEnabled"
										:rules="[{ required: false, message: '开启采集', trigger: 'blur' }]">
										<el-switch v-model="form.dbSourceOpsAction.metadataEnabled"
											active-color="#13ce66" inactive-color="#ff4949" :active-value="1"
											:inactive-value="0">
										</el-switch>
									</el-form-item>
								</el-col>
								<el-col :span="12">
									<el-form-item label="采集时间" prop="dbSourceOpsAction.metadataCron"
										:rules="[{ required: form.dbSourceOpsAction.metadataEnabled == 1 ? true : false, message: '采集时间', trigger: 'blur' }]">
										<el-input v-model="form.dbSourceOpsAction.metadataCron" placeholder="采集时间"
											readonly="" size="small">
											<el-button slot="append" @click="showDialog(0)">corn</el-button>
										</el-input>
									</el-form-item>
								</el-col>
							</el-row>
							<!--表维护开始-->
							<el-row v-if="form.enableTableMaintenance==1">
								<el-col :span="12">
									<el-form-item label="开启维护" prop="dbSourceOpsAction.maintenanceEnabled"
										:rules="[{ required: false, message: '开启维护', trigger: 'blur' }]">
										<el-switch v-model="form.dbSourceOpsAction.maintenanceEnabled"
											active-color="#13ce66" inactive-color="#ff4949" :active-value="1"
											:inactive-value="0">
										</el-switch>
									</el-form-item>
								</el-col>
								<el-col :span="12">
									<el-form-item label="维护时间" prop="dbSourceOpsAction.maintenanceCron"
										:rules="[{ required: form.dbSourceOpsAction.maintenanceEnabled == 1 ? true : false, message: '维护时间', trigger: 'blur' }]">
										<el-input v-model="form.dbSourceOpsAction.maintenanceCron" placeholder="维护时间"
											readonly="" size="small">
											<el-button slot="append" @click="showDialog(1)">corn</el-button>
										</el-input>
									</el-form-item>
								</el-col>
							</el-row>
							<el-row v-if="form.dbSourceOpsAction.maintenanceEnabled==1">
								<el-col :span="8">
									<el-form-item label="合并小文件" prop="dbSourceOpsAction.rewriteDataFilesEnabled">
										<el-switch v-model="form.dbSourceOpsAction.rewriteDataFilesEnabled"
											active-color="#13ce66" @change="handleChange" inactive-color="#ff4949"
											:active-value="1" :inactive-value="0">
										</el-switch>
									</el-form-item>
								</el-col>
								<el-col :span="8">
									<el-form-item label="合并manifest" prop="dbSourceOpsAction.rewriteManifestsEnabled">
										<el-switch v-model="form.dbSourceOpsAction.rewriteManifestsEnabled"
											active-color="#13ce66" @change="handleChange" inactive-color="#ff4949"
											:active-value="1" :inactive-value="0">
										</el-switch>
									</el-form-item>
								</el-col>
								<el-col :span="8">
									<el-form-item label="清理快照" prop="dbSourceOpsAction.expireSnapshotsEnabled">
										<el-switch v-model="form.dbSourceOpsAction.expireSnapshotsEnabled"
											active-color="#13ce66" @change="handleChange" inactive-color="#ff4949"
											:active-value="1" :inactive-value="0">
										</el-switch>
									</el-form-item>
								</el-col>
							</el-row>
							<el-row v-if="form.dbSourceOpsAction.expireSnapshotsEnabled==1">
								<el-col :span="8">
									<el-form-item label="频率" prop="dbSourceOpsAction.expireSnapshotsMethod"
										:rules="[{ required: form.dbSourceOpsAction.expireSnapshotsEnabled == 1, message: '请选择清理频率', trigger: 'change' }]">
										<el-select v-model="form.dbSourceOpsAction.expireSnapshotsMethod" size="small"
											@change="onExpireSnapshotsMethodChange">
											<el-option v-for="item in icebergFrequency" :key="item.value"
												:label="item.name" :value="item.value" :disabled="item.disabled">
											</el-option>
										</el-select>
									</el-form-item>
								</el-col>
								<el-col :span="16">
									<table border="0" cellspacing="0" callpadding="0">
										<tr>
											<td>
												&nbsp;&nbsp;清理<el-form-item
													prop="dbSourceOpsAction.expireSnapshotsClearTime" label-width="0"
													style="display:inline-block;margin-bottom:0;vertical-align:middle;position:relative"
													:rules="[{ required: form.dbSourceOpsAction.expireSnapshotsEnabled == 1, message: '请输入清理时间', trigger: 'change' }]">
													<el-input-number
														v-model="form.dbSourceOpsAction.expireSnapshotsClearTime"
														:min="1" :max="1000" @change="handleChange" label="清理时间"
														size="small" :controls="false"></el-input-number>
												</el-form-item>{{form.dbSourceOpsAction.expireSnapshotsMethod==$IcebergFrequency.Enum.HOURLY?'小时':'天'}}前快照,
												至少保留最近<el-form-item prop="dbSourceOpsAction.expireSnapshotsRetainLast"
													label-width="0"
													style="display:inline-block;margin-bottom:0;vertical-align:middle;position:relative"
													:rules="[{ required: form.dbSourceOpsAction.expireSnapshotsEnabled == 1, message: '请输入保留快照数', trigger: 'change' }]">
													<el-input-number
														v-model="form.dbSourceOpsAction.expireSnapshotsRetainLast"
														:min="1" :max="1000" @change="handleChange" label="保留快照数"
														size="small" :controls="false"></el-input-number>
												</el-form-item>个快照
											</td>
										</tr>
									</table>
								</el-col>
							</el-row>
							<!--表维护结束-->
							<el-form-item label="文件系统" prop="defaultFs" v-show="form.sourceType==2"
								:rules="[{required: fileSystemCheck, message: '请输入文件系统', trigger: 'blur'},{min:1,max:64,message:'文件系统长度不能超过64个字符'}]">
								<el-input v-model="form.defaultFs" placeholder="请输入文件系统" size="small" maxlength="64"
									clearable></el-input>
							</el-form-item>
							<el-row>
								<el-col :span="4"><el-form-item label="Kerberos认证" prop="isKerberos"
										v-show="form.sourceType==2">
										<el-switch v-model="form.haveKerberos" active-color="#13ce66"
											inactive-color="#ff4949" :active-value="1" :inactive-value="0">
										</el-switch>
									</el-form-item></el-col>
								<el-col :span="10"><el-form-item label="Kerberos路径" prop="kerberosKeytabFilePath"
										v-show="form.sourceType==2"
										:rules="[{required: form.haveKerberos==1?true:false, message: '请输入Kerberos路径', trigger: 'blur'},{min:1,max:128,message:'Kerberos路径长度不能超过128个字符'}]">
										<el-input v-model="form.kerberosKeytabFilePath" placeholder="请输入Kerberos路径"
											size="small" maxlength="128" clearable></el-input>
									</el-form-item></el-col>
								<el-col :span="10"><el-form-item label="Principal" prop="kerberosPrincipal"
										v-show="form.sourceType==2"
										:rules="[{required: form.haveKerberos==1?true:false, message: '请输入Principal', trigger: 'blur'},{min:1,max:128,message:'Principal长度不能超过128个字符'}]">
										<el-input v-model="form.kerberosPrincipal" placeholder="请输入Principal"
											size="small" maxlength="128" clearable></el-input>
									</el-form-item></el-col>
							</el-row>
						</el-form>
					</div>
				</div>
				<div class="tcenter">
					<span>
						<el-button size="small" type="danger" icon="el-icon-refresh"
							@click="testConnect('formRef')">测式连接</el-button>
						&nbsp;&nbsp;&nbsp;&nbsp;
						<el-button size="small" @click="prevStep">上一步</el-button>
						<el-button size="small" type="primary" :loading="loading"
							@click="onSubmit('formRef')">确 定</el-button>
					</span>
				</div>
			</el-carousel-item>
		</el-carousel>
		<el-dialog class="schedue-dialog" :title="dialogTitle" :visible.sync="showCron" :close-on-click-modal="false"
			:top="dialogTop" append-to-body>
			<vcrontab @hide="showCron=false" @fill="crontabFill" hideComponent="['second',','year']"
				:expression="expression"></vcrontab>
		</el-dialog>
	</el-dialog>
</template>
<script>
	import vcrontab from "vcrontab";
	import {
		dialogMixin,
		dicts
	} from "@/mixins/mixins";
	export default {
		name: 'dbSourceForm',
		components: {
			vcrontab
		},
		props: {

		},
		mixins: [dialogMixin, dicts],
		data() {
			return {
				rules: {},
				loading: false,
				dialogVisible: false,
				expression: "",
				showCron: false,
				cronIndex: 0,
				dbSourceTypeData: [],
				dbSourceType: [],
				icebergFrequency: [],
				fileSystemCheck: false,
				kerberosCheck: false,
				showButton: false,
				dbCatalogs: [],
				dbSchemas: [],
				queryParams: {
					sourceTypeName: '',
					dbSourceType: ''
				},
				dbDialects: [],
				form: {
					isCatalog: 0,
					isSchema: 0,
					isAccount: 0,
					isPassword: 0,
					sourceTypeName: undefined,
					sourceType: undefined,
					dbSourceId: undefined,
					//数据源类型
					sourceTypeId: undefined,
					//数据源名称
					dbSourceName: undefined,
					//JDBC_URL
					jdbcUrl: undefined,
					//驱动
					jdbcDrive: undefined,
					//用户名
					userName: '',
					//密码
					password: '',
					//加密盐值
					salt: undefined,
					dbCatalog: '',
					dbSchema: '',
					//描述
					description: undefined,
					//文件系统
					defaultFs: '',
					//是否有Kerberos认证
					haveKerberos: 0,
					//keytab文件路径
					kerberosKeytabFilePath: '',
					//Kerberos认证Principal名
					kerberosPrincipal: '',
					//文件类型
					fileType: '',
					//iceberg.uri
					icebergUrl: undefined,
					//warehouse
					warehouse: undefined,
					//s3.endpoint
					s3Endpoint: undefined,
					//s3.accessKeyId
					s3Accesskeyid: undefined,
					//s3.secretAccessKey
					s3Secretaccesskey: undefined,
					//s3.region
					s3Region: undefined,
					//是否能连接
					isConn: 0,
					//引用次数
					quoteNum: undefined,
					//运维配置
					isCollectionMetadata: 0,
					enableTableMaintenance: 0,
					showOrder: 1,
					allowEdit: 1,
					allowDelete: 1,
					enable: 1,
					dbSourceOpsAction: {
						//主键
						opsActionId: undefined,
						//所属数据源
						dbSourceId: undefined,
						//定时任务 1 开关
						metadataEnabled: undefined,
						//采集调度时间
						metadataCron: undefined,
						//采集下次执行时间
						metadataNextExecuteTime: undefined,


						maintenanceEnabled: undefined,
						//合并小文件
						rewriteDataFilesEnabled: undefined,
						//过期快照
						expireSnapshotsEnabled: undefined,
						//保留最近 N 个
						expireSnapshotsRetainLast: undefined,
						//清理方式
						expireSnapshotsMethod: undefined,
						//清时时间
						expireSnapshotsClearTime: undefined,
						//清理孤儿文件
						removeOrphanFilesEnabled: undefined,
						//宽限期，NULL → 默认 24 小时
						removeOrphanFilesOlderHours: undefined,
						//合并细碎的 manifest 文件
						rewriteManifestsEnabled: undefined,
						//表维护定时
						maintenanceCron: undefined,
						//表维护下次执行时间
						maintenanceNextExecuteTime: undefined,
						showOrder: 1,
						allowEdit: 1,
						allowDelete: 1,
						enable: 1
					}
				}
			}
		},
		watch: {
			'form.isCollectionMetadata'() {
				this.syncOpsAction();
			},
			'form.enableTableMaintenance'() {
				this.syncOpsAction();
			},
			'form.dbSourceOpsAction.metadataEnabled'() {
				this.syncOpsAction();
			},
			'form.dbSourceOpsAction.maintenanceEnabled'(val) {
				if (val == 1) {
					const ops = this.form.dbSourceOpsAction;
					ops.rewriteDataFilesEnabled = 1;
					ops.rewriteManifestsEnabled = 1;
					ops.expireSnapshotsEnabled = 1;
					ops.expireSnapshotsMethod = 1;
					ops.expireSnapshotsClearTime = 10;
					ops.expireSnapshotsRetainLast = 10;
				}
				this.syncOpsAction();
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
			syncOpsAction() {
				const ops = this.form.dbSourceOpsAction || (this.form.dbSourceOpsAction = {});
				if (this.form.isCollectionMetadata != 1) {
					ops.metadataEnabled = 0;
				} else if (ops.metadataEnabled == null) {
					ops.metadataEnabled = 0;
				}
				if (ops.metadataEnabled != 1) {
					ops.metadataCron = '';
				}
				if (this.form.enableTableMaintenance != 1) {
					ops.maintenanceEnabled = 0;
				} else if (ops.maintenanceEnabled == null) {
					ops.maintenanceEnabled = 0;
				}
				if (ops.maintenanceEnabled != 1) {
					ops.maintenanceCron = '';
					ops.rewriteDataFilesEnabled = 0;
					ops.rewriteManifestsEnabled = 0;
					ops.expireSnapshotsEnabled = 0;
				}
			},
			onExpireSnapshotsMethodChange(val) {
				const ops = this.form.dbSourceOpsAction || (this.form.dbSourceOpsAction = {});
				ops.expireSnapshotsRetainLast = val == this.$IcebergFrequency.Enum.HOURLY ? 100 : 20;
			},
			showDialog(cronIndex) {
				switch (cronIndex) {
					case 0:
						this.expression = this.form.dbSourceOpsAction.metadataCron;
						break;
					case 1:
						this.expression = this.form.dbSourceOpsAction.maintenanceCron;
						break;
				}
				this.showCron = true;
				this.cronIndex = cronIndex;
			},
			crontabFill(value) {
				switch (this.cronIndex) {
					case 0:
						this.form.dbSourceOpsAction.metadataCron = value;
						break;
					case 1:
						this.form.dbSourceOpsAction.maintenanceCron = value;
						break;
				}
			},
			validateExpireSnapshots() {
				const ops = this.form.dbSourceOpsAction;
				if (ops.expireSnapshotsEnabled != 1) {
					return true;
				}
				const fields = [
					['expireSnapshotsMethod', '请选择清理频率'],
					['expireSnapshotsClearTime', '请输入清理时间'],
					['expireSnapshotsRetainLast', '请输入保留快照数']
				];
				for (let i = 0; i < fields.length; i++) {
					const value = ops[fields[i][0]];
					if (value == null || value === '') {
						this.$message.error(fields[i][1]);
						return false;
					}
				}
				return true;
			},
			handleChange() {},
			openWin() {
				let that = this;
				this.initDict("DB_TYPE", function(res) {
					that.dbSourceType = res.data;
				}, function(error) {

				});
				this.initDict("DB_DIALECT", function(res) {
					that.dbDialects = res.data;
				}, function(error) {

				});
				this.initDict("ICEBERG_FREQUENCY", function(res) {
					that.icebergFrequency = (res.data || []).map(item => Object.assign({}, item, {
						value: /^\d+$/.test(String(item.value)) ? Number(item.value) : item.value
					}));
				}, function(error) {

				});
				this.initData(this.queryParams);
			},
			closeWin() {
				this.dialogVisible = false;
				this.showCron = false;
				this.expression = '';
				this.cronIndex = 0;
				this.dbSourceTypeData = [];
				this.form = this.$options.data().form;
				this.$refs['carouselRef'].setActiveItem(0);
				this.showButton = false;
			},
			initData(queryParams) {
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/etl/dbSourceType/queryAll", queryParams).then(
					res => {
						this.loading = false;
						this.dbSourceTypeData = res.data;
					}).catch(error => {
					this.loading = false;
				});
			},
			kerberosChange(val) {
				this.kerberosCheck = false;
				if (val == 1) {
					this.kerberosCheck = true;
				}
			},
			editDbSource(row) {
				this.$refs['carouselRef'].setActiveItem(1);
				this.showButton = true;
				this.form.jdbcDrive = row.jdbcDrive;
				this.form.sourceType = row.sourceType;
				this.form.sourceTypeId = row.sourceTypeId;
				this.form.isCatalog = row.isCatalog;
				this.form.isSchema = row.isSchema;
				this.form.isAccount = row.isAccount;
				this.form.isPassword = row.isPassword;
				this.form.isCollectionMetadata = row.isCollectionMetadata;
				this.form.enableTableMaintenance = row.enableTableMaintenance;
			},
			prevStep() {
				this.$refs['carouselRef'].setActiveItem(0);
				this.showButton = false;
				this.form.jdbcDrive = "";
				this.form.sourceType = 1;
				this.fileSystemCheck = false;
			},
			loadDbCatalog(formName) {
				if (!this.form.jdbcUrl) {
					this.$message.error('请输入JDBC_URL');
					return;
				}
				if (!this.form.jdbcDrive) {
					this.$message.error('请输入驱动');
					return;
				}
				if (!this.form.userName && this.form.isAccount == 1) {
					this.$message.error('请输入用户名');
					return;
				}
				if (!this.form.password && this.form.isPassword == 1) {
					this.$message.error('请输入密码');
					return;
				}
				const sendForm = {
					...this.form,
					dbSourceOpsAction: undefined
				};
				this.$ajax.post(this.getContentPath() + "/admin/etl/dbSource/queryDbSourcesDbCatalog",sendForm).then(
					res => {
						this.$message({
							message: 'catalog载入成功',
							type: 'success'
						});
						this.dbCatalogs = res.data;
					}).catch(err => {

				});
			},
			loadDbSchema(formName) {
				if (!this.form.jdbcUrl) {
					this.$message.error('请输入JDBC_URL');
					return;
				}
				if (!this.form.jdbcDrive) {
					this.$message.error('请输入驱动');
					return;
				}
				if (!this.form.userName && this.form.isAccount == 1) {
					this.$message.error('请输入用户名');
					return;
				}
				if (!this.form.password && this.form.isPassword == 1) {
					this.$message.error('请输入密码');
					return;
				}
				if (!this.form.dbCatalog && this.form.isDbCatalog == 1) {
					this.$message.error('请选择catalog');
					return;
				}
				const sendForm = {
					...this.form,
					dbSourceOpsAction: undefined
				};
				this.$ajax.post(this.getContentPath() + "/admin/etl/dbSource/queryDbSourcesDbSchema", sendForm).then(
					res => {
						this.$message({
							message: 'Schemas载入成功',
							type: 'success'
						});
						this.dbSchemas = res.data;
					}).catch(err => {

				});
			},
			testConnect(formName) {
				const sendForm = {
					...this.form,
					dbSourceOpsAction: undefined
				};
				this.$refs[formName].validate((valid) => {
					if (valid) {
						this.$ajax.post(this.getContentPath() + "/admin/etl/dbSource/testConnect", sendForm).then(
							res => {
								if (res.data.connect) {
									this.$message({
										message: res.data.message,
										type: 'success'
									});
									this.form.isConn = 1;
									return;
								}
								this.$message.error(res.data.message);
							}).catch(err => {

						});
					} else {
						return false;
					}
				});
			},
			reloadPage() {
				this.initData(this.queryParams);
			},
			refreshPage() {
				this.queryParams = this.$options.data().queryParams;
				this.initData(this.queryParams);
			},
			searchPage() {
				this.initData(this.queryParams);
			},
			getContentPath() {
				return this.$app.global.systemPath;
			},
			onSubmit(formName) {
				this.syncOpsAction();
				if (!this.validateExpireSnapshots()) {
					return;
				}
				if (this.form.isConn == 0) {
					this.$message.error('请先测式数据库连接,测式通过后才能保存');
					return;
				}
				this.$refs[formName].validate((valid) => {
					if (valid) {
						if (this.form.isAccount != 1) {
							this.form.userName = '';
						}
						if (this.form.isPassword != 1) {
							this.form.password = '';
						}
						if (this.form.isCatalog != 1) {
							this.form.dbCatalog = '';
						}
						if (this.form.isSchema != 1) {
							this.form.dbSchema = '';
						}
						this.loading = true;
						const sendForm = {
							...this.form,
							dbSourceOpsAction: JSON.stringify(this.form.dbSourceOpsAction)
						};
						this.$ajax.post(this.getContentPath() + "/admin/etl/dbSource/saveOrUpdate", sendForm)
							.then(res => {
								this.loading = false;
								const eventType = this.form.dbSourceId == '' ? 1 : 2;
								this.$emit('eventCallBack', eventType);
								this.closeWin();
							}).catch(err => {
								this.loading = false;
							});
					} else {
						return false;
					}
				});
			}
		}
	}
</script>
<style scoped="scoped">
	::v-deep .el-scrollbar__view {
		width: 100%;
	}

	.db-source-type-list {
		width: 100%;
		height: 100%;

		ul {
			list-style-type: none;
			width: 100%;
			height: 100%;
			padding: 0px;
			margin: 0px;

			li {
				list-style-type: none;
				width: 190px;
				height: 125px;
				float: left;
				padding: 5px;

				.text {
					width: 100%;
					padding-bottom: 5px;
					text-align: center;
				}
			}
		}



	}
</style>