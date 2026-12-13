<template>
	<el-dialog :title="dialogTitle" :visible.sync="dialogVisible" :close-on-click-modal="false" :width="dialogWidth"
		@opened="openWin" @close="closeWin" :top="dialogTop" append-to-body>
		<table border="0" cellspacing="0" callpadding="0" width="100%" style="height: 100%;">
			<tr>
				<td width="20%">
					<el-menu default-active="1" v-model="activeIndex" class="el-menu-vertical-demo"
						@select="handleMenuSelect">
						<el-menu-item index="1">
							<i class="el-icon-menu"></i>
							<span slot="title">基础配置</span>
						</el-menu-item>
						<el-menu-item index="5">
							<i class="el-icon-menu"></i>
							<span slot="title">存储配置</span>
						</el-menu-item>
						<el-menu-item index="2" v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN">
							<i class="el-icon-menu"></i>
							<span slot="title">Yarn配置</span>
						</el-menu-item>
						<el-menu-item index="7" v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
							<i class="el-icon-menu"></i>
							<span slot="title">Nomad配置</span>
						</el-menu-item>
						<el-menu-item index="3">
							<i class="el-icon-menu"></i>
							<span slot="title">Datax配置</span>
						</el-menu-item>
						<el-menu-item index="4">
							<i class="el-icon-menu"></i>
							<span slot="title">Sql执行器</span>
						</el-menu-item>
						<el-menu-item index="8">
							<i class="el-icon-menu"></i>
							<span slot="title">通用执行器</span>
						</el-menu-item>
						<el-menu-item index="6">
							<i class="el-icon-menu"></i>
							<span slot="title">Flink配置</span>
						</el-menu-item>

					</el-menu>
				</td>
				<td width="80%" valign="top">
					<el-scrollbar wrap-class="scrollbar-wrapper" :style="{height:dialogHeight}">
						<el-form ref="formRef" :model="form" label-width="220px" :rules="rules">
							<el-card class="box-card" id="baseContainer">
								<div slot="header" class="clearfix">
									<span>基础配置</span>
								</div>
								<el-form-item label="配置名称" prop="conf.confName"
									:rules="[{required: true, message: '请输入配置名称', trigger: 'blur'},{min:1,max:64,message:'配置名称长度不能超过64个字符'}]">
									<el-input v-model="form.conf.confName" placeholder="请输入配置名称" size="small"
										maxlength="64" clearable></el-input>
								</el-form-item>
								<el-form-item label="jdk路径" prop="confBase.jdkPath"
									:rules="[{required: true, message: '请输入jdk路径', trigger: 'blur'},{min:1,max:128,message:'jdk路径长度不能超过128个字符'}]">
									<el-input v-model="form.confBase.jdkPath" placeholder="请输入jdk路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="初始堆大小" prop="confBase.xms"
									:rules="[{required: true, message: '请输入初始堆大小', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confBase.xms"
										controls-position="right" size="small" placeholder="请输入初始堆大小" :min="128"
										:max="10240" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="最大堆大小" prop="confBase.xmx"
									:rules="[{required: true, message: '请输入最大堆大小', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confBase.xmx"
										controls-position="right" size="small" placeholder="请输入最大堆大小" :min="512"
										:max="10240" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="datax日志上报地址" prop="confBase.dataxLogService"
									:rules="[{required: true, message: '请输入datax日志上报地址', trigger: 'blur'},{min:1,max:128,message:'datax日志上报地址长度不能超过128个字符'}]">
									<el-input v-model="form.confBase.dataxLogService" placeholder="请输入datax日志上报地址"
										size="small" maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="任务脚本地址" prop="confBase.jobService"
									:rules="[{required: true, message: '请输入任务脚本地址', trigger: 'blur'},{min:1,max:128,message:'任务脚本地址度不能超过128个字符'}]">
									<el-input v-model="form.confBase.jobService" placeholder="请输入任务脚本地址" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<!-- 								<el-form-item label="开启集群" prop="confBase.isEnableCluster">
									<el-switch v-model="form.confBase.isEnableCluster" active-color="#13ce66"
										:active-value="1" :inactive-value="0" inactive-color="#ff4949">
									</el-switch>
								</el-form-item> -->
								<el-form-item label="调度方式" prop="confBase.taskSchedulerType"
									:rules="[{required: true, message: '请选择调度方式', trigger: 'blur'}]">
									<el-select v-model="form.confBase.taskSchedulerType" placeholder="请选择存储方式"
										size="small" class="max-width-100-ratio">
										<el-option v-for="item in taskSchedulerTypes" :key="item.value"
											:label="item.name" :value="item.value">
										</el-option>
									</el-select>
								</el-form-item>
							</el-card>
							<el-card class="box-card" id="storeContainer">
								<div slot="header" class="clearfix">
									存储配置<span class="fright cred f12">如果选择HDFS请正确配置好集群</span>
								</div>
								<el-form-item label="存储方式" prop="confStore.storeType"
									:rules="[{required: true, message: '请输入存储方式', trigger: 'blur'}]">
									<el-select v-model="form.confStore.storeType" placeholder="请选择存储方式" size="small"
										class="max-width-100-ratio" @change="handleStoreTypeChange">
										<el-option v-for="item in storeTypes" :key="item.value" :label="item.name"
											:value="item.value">
										</el-option>
									</el-select>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.RUSTFS==form.confStore.storeType||$StoreType.Enum.SEAWEEDFS==form.confStore.storeType" label="服务端点"
									prop="confStore.endpoint"
									:rules="[{required: true, message: '请输入服务端点', trigger: 'blur'},{min:1,max:64,message:'服务端点长度不能超过64个字符'}]">
									<el-input v-model="form.confStore.endpoint" placeholder="请输入服务端点" size="small"
										maxlength="64" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.RUSTFS==form.confStore.storeType||$StoreType.Enum.SEAWEEDFS==form.confStore.storeType" label="访问密钥"
									prop="confStore.accessKey"
									:rules="[{required: true, message: '请输入访问密钥', trigger: 'blur'},{min:1,max:128,message:'访问密钥长度不能超过128个字符'}]">
									<el-input v-model="form.confStore.accessKey" placeholder="请输入访问密钥" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.RUSTFS==form.confStore.storeType||$StoreType.Enum.SEAWEEDFS==form.confStore.storeType" label="安全密钥"
									prop="confStore.secretKey"
									:rules="[{required: true, message: '请输入安全密钥', trigger: 'blur'},{min:1,max:128,message:'安全密钥长度不能超过128个字符'}]">
									<el-input v-model="form.confStore.secretKey" placeholder="请输入安全密钥" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.HDFS==form.confStore.storeType" label="defaultFS"
									prop="confStore.endpoint"
									:rules="[{required: true, message: '请输入defaultFS', trigger: 'blur'},{min:1,max:64,message:'defaultFS长度不能超过64个字符'}]">
									<el-input v-model="form.confStore.endpoint" placeholder="请输入defaultFS" size="small"
										maxlength="64" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.HDFS==form.confStore.storeType" label="hadoop用户"
									prop="confStore.hadoopUserName"
									:rules="[{required: true, message: '请输入hadoop用户', trigger: 'blur'},{min:1,max:64,message:'hadoop用户长度不能超过64个字符'}]">
									<el-input v-model="form.confStore.hadoopUserName" placeholder="请输入hadoop用户"
										size="small" maxlength="64" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.HDFS==form.confStore.storeType" label="安全认证"
									prop="confStore.isKerberos">
									<el-switch v-model="form.confStore.isKerberos" :active-value="1" :inactive-value="0"
										size="small">
									</el-switch>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.HDFS==form.confStore.storeType" label="身份标识"
									prop="confStore.principal"
									:rules="[{required: form.confStore.isKerberos===1, message: '请输入身份标识', trigger: 'blur'},{min:1,max:64,message:'身份标识长度不能超过64个字符'}]">
									<el-input v-model="form.confStore.principal" placeholder="请输入身份标识principal"
										size="small" maxlength="64" clearable></el-input>
								</el-form-item>
								<el-form-item v-if="$StoreType.Enum.HDFS==form.confStore.storeType" label="密钥文件"
									prop="confStore.keytab"
									:rules="[{required: form.confStore.isKerberos===1, message: '请输入密钥文件路径', trigger: 'blur'},{min:1,max:64,message:'密钥文件路径长度不能超过64个字符'}]">
									<el-input v-model="form.confStore.keytab" placeholder="请输入密钥文件路径keytab" size="small"
										maxlength="64" clearable></el-input>
								</el-form-item>
							</el-card>
							<el-card class="box-card" id="yarnContainer"
								v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN">
								<div slot="header" class="clearfix">
									<span>Yarn配置</span>
								</div>
								<el-form-item label="yarn执行器路径" prop="confYarn.yarnPath"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入yarn执行器路径', trigger: 'blur'},{min:1,max:128,message:'yarn执行器路径长度不能超过128个字符'}]">
									<el-input v-model="form.confYarn.yarnPath" placeholder="请输入yarn执行器路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="yarn程序主类" prop="confYarn.yarnMainClass"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入yarn程序主类', trigger: 'blur'},{min:1,max:128,message:'yarn程序主类长度不能超过128个字符'}]">
									<el-input v-model="form.confYarn.yarnMainClass" placeholder="请输入yarn程序主类"
										size="small" maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="任务容器数量​" prop="confYarn.numContainers"
									:rules="[{required:form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入任务容器数量​', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.numContainers"
										controls-position="right" size="small" placeholder="请输入任务容器数量" :min="1"
										:max="100" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="每个任务容器的内存(单位:M)" prop="confYarn.containerMemory"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入每个任务容器的内存', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.containerMemory"
										controls-position="right" size="small" placeholder="请输入每个任务容器的内存" :min="1024"
										:max="10240" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="每个任务容器的CPU核心数" prop="confYarn.containerVcores"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入每个任务容器的CPU核心数', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.containerVcores"
										controls-position="right" size="small" placeholder="请输入每个任务容器的CPU核心数" :min="1"
										:max="100" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="容器的内存(单位:M)" prop="confYarn.masterMemory"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入容器的内存', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.masterMemory"
										controls-position="right" size="small" placeholder="请输入容器的内存" :min="1024"
										:max="10240" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="AM容器的CPU核心数" prop="confYarn.masterVcores"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入AM容器的CPU核心数', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.masterVcores"
										controls-position="right" size="small" placeholder="请输入请输入AM容器的CPU核心数" :min="1"
										:max="100" :controls="false"></el-input-number>
								</el-form-item>
								<el-form-item label="优先级​" prop="confYarn.priority"
									:rules="[{required:form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入优先级​', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confYarn.priority"
										controls-position="right" size="small" placeholder="请输入优先级" :min="1" :max="100"
										:controls="false"></el-input-number>
								</el-form-item>
							</el-card>
							<el-card class="box-card" id="nomadContainer"
								v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
								<div slot="header" class="clearfix">
									<span>Nomad配置</span>
								</div>
								<el-form-item label="Nomad地址" prop="confNomad.nomadAddress"
									:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入Nomad地址', trigger: 'blur'},{min:1,max:54,message:'Nomad地址长度不能超过54个字符'}]">
									<el-input v-model="form.confNomad.nomadAddress" placeholder="请输入Nomad地址"
										size="small" maxlength="54" clearable></el-input>
								</el-form-item>
								<el-row>
									<el-col :span="12">
										<el-form-item label="启用认证" prop="confNomad.isAuthEnabled">
											<el-switch v-model="form.confNomad.isAuthEnabled" :active-value="1"
												:inactive-value="0" active-color="#13ce66" inactive-color="#ff4949">
											</el-switch>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="命名空间 " prop="confNomad.namespace"
											:rules="[{required: true, message: '请输入命名空间', trigger: 'blur'}]">
											<el-input v-model="form.confNomad.namespace" placeholder="请输入命名空间"
												size="small" maxlength="54" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>

								<el-form-item label="token " prop="confNomad.token"
									:rules="[{required: form.confNomad.isAuthEnabled===1?true:false, message: '请输入token', trigger: 'blur'}]">
									<el-input v-model="form.confNomad.token" placeholder="请输入token" size="small"
										maxlength="54" clearable></el-input>
								</el-form-item>
								<el-row>
									<el-col :span="12">
										<el-form-item label="日志文件数(范围:1-100)" prop="confNomad.maxFiles"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入日志文件数', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confNomad.priority" controls-position="right" size="small"
												placeholder="请输入日志文件数" :min="1" :max="100"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="日志大小(范围:10-100M)" prop="confNomad.maxFileSize"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入日志文件大小', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confNomad.maxFileSize" controls-position="right"
												size="small" placeholder="请输入日志文件大小" :min="10" :max="100"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务停止超时时间(范围:1-60秒)" prop="confNomad.killTimeout"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务停止超时时间', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confNomad.killTimeout" controls-position="right"
												size="small" placeholder="请输入任务停止超时时间" :min="1" :max="60"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="优先级(范围:1-100)" prop="confNomad.priority"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入优先级', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confNomad.priority" controls-position="right" size="small"
												placeholder="请输入优先级" :min="1" :max="100"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
							</el-card>
							<el-card class="box-card" id="dataxContainer">
								<div slot="header" class="clearfix">
									<span>Datax配置</span>
								</div>
								<el-form-item label="datax路径" prop="confDatax.dataxPath"
									:rules="[{required: true, message: '请输入datax路径', trigger: 'blur'},{min:1,max:128,message:'datax路径长度不能超过128个字符'}]">
									<el-input v-model="form.confDatax.dataxPath" placeholder="请输入datax路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<!-- 								<el-form-item label="服务端地址" prop="confDatax.dataxService"
									:rules="[{required: false, message: '请输入服务端地址', trigger: 'blur'},{min:1,max:128,message:'服务端地址长度不能超过128个字符'}]">
									<el-input v-model="form.confDatax.dataxService" placeholder="请输入服务端地址" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item> -->
								<el-form-item label="桶名称" prop="confDatax.bucketName"
									:rules="[{required: true, message: '请输入桶名称', trigger: 'blur'},{min:1,max:32,message:'桶名称长度不能超过32个字符'}]">
									<el-input v-model="form.confDatax.bucketName" placeholder="请输入桶名称" size="small"
										maxlength="32" clearable></el-input>
								</el-form-item>
								<el-form-item label="脚本路径" prop="confDatax.scriptPath"
									:rules="[{required: true, message: '请输入脚本路径', trigger: 'blur'},{min:1,max:128,message:'脚本路径长度不能超过128个字符'}]">
									<el-input v-model="form.confDatax.scriptPath" placeholder="请输入脚本路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="Jvm(单位:M)" prop="confDatax.dataxJvm"
									:rules="[{required: true, message: '请输入Jvm', trigger: 'blur'}]">
									<el-input-number class="max-width-100-ratio" v-model="form.confDatax.dataxJvm"
										controls-position="right" size="small" placeholder="请输入Jvm" :min="1024"
										:max="10240" :controls="false"></el-input-number>
								</el-form-item>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN">
									<el-col :span="12">
										<el-form-item label="AppName" prop="confDatax.dataxAppName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入AppName', trigger: 'blur'},{min:1,max:32,message:'AppName长度不能超过32个字符'}]">
											<el-input v-model="form.confDatax.dataxAppName" placeholder="请输入AppName"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="队列" prop="confDatax.dataxQueue"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入datax使用的队列', trigger: 'blur'}]">
											<el-input v-model="form.confDatax.dataxQueue" placeholder="请输入datax使用的队列"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="任务组名称" prop="confDatax.taskGroupName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务组名称', trigger: 'blur'},{min:1,max:64,message:'任务组名称长度不能超过64个字符'}]">
											<el-input v-model="form.confDatax.taskGroupName" placeholder="请输入任务组名称"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务名称" prop="confDatax.taskName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务名称', trigger: 'blur'},{min:1,max:64,message:'任务名称长度不能超过64个字符'}]">
											<el-input v-model="form.confDatax.taskName" placeholder="请输入任务名称"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务驱动" prop="confDatax.taskDriver"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务驱动', trigger: 'blur'},{min:1,max:64,message:'任务驱动长度不能超过64个字符'}]">
											<el-input v-model="form.confDatax.taskDriver" placeholder="请输入任务驱动"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务类型" prop="confDatax.jobType"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务类型', trigger: 'blur'},{min:1,max:32,message:'任务类型长度不能超过32个字符'}]">
											<el-input v-model="form.confDatax.jobType" placeholder="请输入任务类型"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="数据中心" prop="confDatax.datacenters"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入数据中心', trigger: 'blur'},{min:1,max:32,message:'数据中心长度不能超过32个字符'}]">
											<el-input v-model="form.confDatax.datacenters" placeholder="请输入数据中心"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="CPU(1核≈1000MHz)" prop="confDatax.nomadCpu"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入CPU资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confDatax.nomadCpu" controls-position="right" size="small"
												placeholder="请输入CPU(1核≈1000)" :min="500" :max="999999"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="内存(单位:M)" prop="confDatax.nomadMemory"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入内存资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confDatax.nomadMemory" controls-position="right"
												size="small" placeholder="请输入内存" :min="1024" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
							</el-card>
							<el-card class="box-card" id="sqlContainer">
								<div slot="header" class="clearfix">
									<span>Sql执行器配置</span>
								</div>
								<el-form-item label="执行器路径" prop="confSql.executePath"
									:rules="[{required: true, message: '请输入执行器路径', trigger: 'blur'},{min:1,max:128,message:'执行器路径长度不能超过128个字符'}]">
									<el-input v-model="form.confSql.executePath" placeholder="请输入执行器路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="桶名称" prop="confSql.bucketName"
									:rules="[{required: true, message: '请输入桶名称', trigger: 'blur'},{min:1,max:32,message:'桶名称长度不能超过32个字符'}]">
									<el-input v-model="form.confSql.bucketName" placeholder="请输入桶名称" size="small"
										maxlength="32" clearable></el-input>
								</el-form-item>
								<el-form-item label="脚本路径" prop="confSql.scriptPath"
									:rules="[{required: true, message: '请输入脚本路径', trigger: 'blur'},{min:1,max:128,message:'脚本路径长度不能超过128个字符'}]">
									<el-input v-model="form.confSql.scriptPath" placeholder="请输入脚本路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-row>
									<el-col :span="12">
										<el-form-item label="执行器初始堆大小" prop="confSql.executeXms"
											:rules="[{required: true, message: '请输入执行器初始堆大小', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confSql.executeXms" controls-position="right" size="small"
												placeholder="请输入执行器初始堆大小" :min="128" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="执行器最大堆大小" prop="confSql.executeXmx"
											:rules="[{required:true, message: '请输入执行器最大堆大小', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confSql.executeXmx" controls-position="right" size="small"
												placeholder="请输入执行器最大堆大小" :min="512" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>

									<el-col :span="12">
										<el-form-item label="logback路径" prop="confSql.logbackPath"
											:rules="[{required:true, message: '请输入logback路径', trigger: 'blur'},{min:1,max:128,message:'logback路径长度不能超过128个字符'}]">
											<el-input v-model="form.confSql.logbackPath" placeholder="请输入logback路径"
												size="small" maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="依懒包路径" prop="confSql.libPath"
											:rules="[{required: true, message: '请输入依懒包路径', trigger: 'blur'},{min:1,max:128,message:'依懒包路径长度不能超过128个字符'}]">
											<el-input v-model="form.confSql.libPath" placeholder="请输入依懒包路径" size="small"
												maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="程序主类" prop="confSql.mainClass"
											:rules="[{required:true, message: '请输入程序主类', trigger: 'blur'},{min:1,max:128,message:'程序主类长度不能超过128个字符'}]">
											<el-input v-model="form.confSql.mainClass" placeholder="请输入程序主类"
												size="small" maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="日志路径" prop="confSql.logPath"
											:rules="[{required: true, message: '请输入日志路径', trigger: 'blur'},{min:1,max:128,message:'日志路径长度不能超过128个字符'}]">
											<el-input v-model="form.confSql.logPath" placeholder="请输入日志路径" size="small"
												maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN">
									<el-col :span="12">
										<el-form-item label="AppName" prop="confSql.executeAppName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入执行器AppName', trigger: 'blur'},{min:1,max:32,message:'执行器AppName长度不能超过32个字符'}]">
											<el-input v-model="form.confSql.executeAppName" placeholder="请输入执行器AppName"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="执行器使用的队列" prop="confSql.executeQueue"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入执行器使用的队列', trigger: 'blur'},{min:1,max:32,message:'执行器使用的队列长度不能超过32个字符'}]">
											<el-input v-model="form.confSql.executeQueue" placeholder="请输入执行器使用的队列"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="任务组名称" prop="confSql.taskGroupName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务组名称', trigger: 'blur'},{min:1,max:64,message:'任务组名称长度不能超过64个字符'}]">
											<el-input v-model="form.confSql.taskGroupName" placeholder="请输入任务组名称"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务名称" prop="confSql.taskName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务名称', trigger: 'blur'},{min:1,max:64,message:'任务名称长度不能超过64个字符'}]">
											<el-input v-model="form.confSql.taskName" placeholder="请输入任务名称" size="small"
												maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务驱动" prop="confSql.taskDriver"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务驱动', trigger: 'blur'},{min:1,max:64,message:'任务驱动长度不能超过64个字符'}]">
											<el-input v-model="form.confSql.taskDriver" placeholder="请输入任务驱动"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务类型" prop="confSql.jobType"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务类型', trigger: 'blur'},{min:1,max:32,message:'任务类型长度不能超过32个字符'}]">
											<el-input v-model="form.confSql.jobType" placeholder="请输入任务类型" size="small"
												maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="数据中心" prop="confSql.datacenters"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入数据中心', trigger: 'blur'},{min:1,max:32,message:'数据中心长度不能超过32个字符'}]">
											<el-input v-model="form.confSql.datacenters" placeholder="请输入数据中心"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="CPU(1核≈1000MHz)" prop="confSql.nomadCpu"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入CPU资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio" v-model="form.confSql.nomadCpu"
												controls-position="right" size="small" placeholder="请输入CPU(1核≈1000)"
												:min="500" :max="999999" :controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="内存(单位:M)" prop="confSql.nomadMemory"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入内存资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confSql.nomadMemory" controls-position="right"
												size="small" placeholder="请输入内存" :min="512" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
							</el-card>
							<el-card class="box-card" id="generalContainer">
								<div slot="header" class="clearfix">
									<span>通用执行器配置</span>
								</div>
								<el-form-item label="执行器路径" prop="confGeneral.executePath"
									:rules="[{required: true, message: '请输入执行器路径', trigger: 'blur'},{min:1,max:128,message:'执行器路径长度不能超过128个字符'}]">
									<el-input v-model="form.confGeneral.executePath" placeholder="请输入执行器路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-form-item label="桶名称" prop="confGeneral.bucketName"
									:rules="[{required: true, message: '请输入桶名称', trigger: 'blur'},{min:1,max:32,message:'桶名称长度不能超过32个字符'}]">
									<el-input v-model="form.confGeneral.bucketName" placeholder="请输入桶名称" size="small"
										maxlength="32" clearable></el-input>
								</el-form-item>
								<el-form-item label="脚本路径" prop="confGeneral.scriptPath"
									:rules="[{required: true, message: '请输入脚本路径', trigger: 'blur'},{min:1,max:128,message:'脚本路径长度不能超过128个字符'}]">
									<el-input v-model="form.confGeneral.scriptPath" placeholder="请输入脚本路径" size="small"
										maxlength="128" clearable></el-input>
								</el-form-item>
								<el-row>
									<el-col :span="12">
										<el-form-item label="执行器初始堆大小" prop="confGeneral.executeXms"
											:rules="[{required: true, message: '请输入执行器初始堆大小', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confGeneral.executeXms" controls-position="right" size="small"
												placeholder="请输入执行器初始堆大小" :min="128" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="执行器最大堆大小" prop="confGeneral.executeXmx"
											:rules="[{required:true, message: '请输入执行器最大堆大小', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confGeneral.executeXmx" controls-position="right" size="small"
												placeholder="请输入执行器最大堆大小" :min="512" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>

									<el-col :span="12">
										<el-form-item label="logback路径" prop="confGeneral.logbackPath"
											:rules="[{required:true, message: '请输入logback路径', trigger: 'blur'},{min:1,max:128,message:'logback路径长度不能超过128个字符'}]">
											<el-input v-model="form.confGeneral.logbackPath" placeholder="请输入logback路径"
												size="small" maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="依懒包路径" prop="confGeneral.libPath"
											:rules="[{required: true, message: '请输入依懒包路径', trigger: 'blur'},{min:1,max:128,message:'依懒包路径长度不能超过128个字符'}]">
											<el-input v-model="form.confGeneral.libPath" placeholder="请输入依懒包路径" size="small"
												maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="程序主类" prop="confGeneral.mainClass"
											:rules="[{required:true, message: '请输入程序主类', trigger: 'blur'},{min:1,max:128,message:'程序主类长度不能超过128个字符'}]">
											<el-input v-model="form.confGeneral.mainClass" placeholder="请输入程序主类"
												size="small" maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="日志路径" prop="confGeneral.logPath"
											:rules="[{required: true, message: '请输入日志路径', trigger: 'blur'},{min:1,max:128,message:'日志路径长度不能超过128个字符'}]">
											<el-input v-model="form.confGeneral.logPath" placeholder="请输入日志路径" size="small"
												maxlength="128" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN">
									<el-col :span="12">
										<el-form-item label="AppName" prop="confGeneral.executeAppName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入执行器AppName', trigger: 'blur'},{min:1,max:32,message:'执行器AppName长度不能超过32个字符'}]">
											<el-input v-model="form.confGeneral.executeAppName" placeholder="请输入执行器AppName"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="执行器使用的队列" prop="confGeneral.executeQueue"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.YARN?true:false, message: '请输入执行器使用的队列', trigger: 'blur'},{min:1,max:32,message:'执行器使用的队列长度不能超过32个字符'}]">
											<el-input v-model="form.confGeneral.executeQueue" placeholder="请输入执行器使用的队列"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="任务组名称" prop="confGeneral.taskGroupName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务组名称', trigger: 'blur'},{min:1,max:64,message:'任务组名称长度不能超过64个字符'}]">
											<el-input v-model="form.confGeneral.taskGroupName" placeholder="请输入任务组名称"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务名称" prop="confGeneral.taskName"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务名称', trigger: 'blur'},{min:1,max:64,message:'任务名称长度不能超过64个字符'}]">
											<el-input v-model="form.confGeneral.taskName" placeholder="请输入任务名称" size="small"
												maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务驱动" prop="confGeneral.taskDriver"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务驱动', trigger: 'blur'},{min:1,max:64,message:'任务驱动长度不能超过64个字符'}]">
											<el-input v-model="form.confGeneral.taskDriver" placeholder="请输入任务驱动"
												size="small" maxlength="64" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="任务类型" prop="confGeneral.jobType"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入任务类型', trigger: 'blur'},{min:1,max:32,message:'任务类型长度不能超过32个字符'}]">
											<el-input v-model="form.confGeneral.jobType" placeholder="请输入任务类型" size="small"
												maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="数据中心" prop="confGeneral.datacenters"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入数据中心', trigger: 'blur'},{min:1,max:32,message:'数据中心长度不能超过32个字符'}]">
											<el-input v-model="form.confGeneral.datacenters" placeholder="请输入数据中心"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item>
									</el-col>
									<el-col :span="12">
										<el-form-item label="CPU(1核≈1000MHz)" prop="confGeneral.nomadCpu"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入CPU资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio" v-model="form.confGeneral.nomadCpu"
												controls-position="right" size="small" placeholder="请输入CPU(1核≈1000)"
												:min="500" :max="999999" :controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
								<el-row v-show="form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD">
									<el-col :span="12">
										<el-form-item label="内存(单位:M)" prop="confGeneral.nomadMemory"
											:rules="[{required: form.confBase.taskSchedulerType===$TaskScheduler.Enum.NOMAD?true:false, message: '请输入内存资源', trigger: 'blur'}]">
											<el-input-number class="max-width-100-ratio"
												v-model="form.confGeneral.nomadMemory" controls-position="right"
												size="small" placeholder="请输入内存" :min="512" :max="10240"
												:controls="false"></el-input-number>
										</el-form-item>
									</el-col>
								</el-row>
							</el-card>
							<el-card class="box-card" id="flinkContainer">
								<div slot="header" class="clearfix">
									<span>Flink器配置</span>
								</div>
								<el-form-item label="是否启用" prop="confFlink.enable">
									<el-switch v-model="form.confFlink.enable" active-color="#13ce66"
										inactive-color="#ff4949" :active-value="1" :inactive-value="0">
									</el-switch>
								</el-form-item>
								<el-form-item v-if="form.confFlink.enable===1" label="Flink地址"
									prop="confFlink.flinkAddress"
									:rules="[{required: true, message: '请输入Flink', trigger: 'blur'},{min:1,max:64,message:'Flink长度不能超过32个字符'}]">
									<el-input v-model="form.confFlink.flinkAddress" placeholder="请输入Flink" size="small"
										maxlength="64" clearable></el-input>
								</el-form-item>
								<el-row>
									<el-col :span="12"><el-form-item v-if="form.confFlink.enable===1" label="桶名称"
											prop="confFlink.bucketName"
											:rules="[{required: true, message: '请输入桶名称', trigger: 'blur'},{min:1,max:32,message:'桶名称长度不能超过32个字符'}]">
											<el-input v-model="form.confFlink.bucketName" placeholder="请输入桶名称"
												size="small" maxlength="32" clearable></el-input>
										</el-form-item></el-col>
									<el-col :span="12"><el-form-item v-if="form.confFlink.enable===1" label="脚本路径"
											prop="confFlink.scriptPath"
											:rules="[{required: true, message: '请输入脚本路径', trigger: 'blur'},{min:1,max:128,message:'脚本路径长度不能超过128个字符'}]">
											<el-input v-model="form.confFlink.scriptPath" placeholder="请输入脚本路径"
												size="small" maxlength="128" clearable></el-input>
										</el-form-item></el-col>
									<el-col :span="12"><el-form-item v-if="form.confFlink.enable===1"
											label="Checkpoint路径" prop="confFlink.checkpointPath"
											:rules="[{required: true, message: '请输入Checkpoint路径', trigger: 'blur'},{min:1,max:128,message:'Checkpoint路径长度不能超过128个字符'}]">
											<el-input v-model="form.confFlink.checkpointPath"
												placeholder="请输入Checkpoint路径" size="small" maxlength="128"
												clearable></el-input>
										</el-form-item></el-col>
									<el-col :span="12"><el-form-item v-if="form.confFlink.enable===1"
											label="Savepoint路径" prop="confFlink.savepointPath"
											:rules="[{required: true, message: '请输入Savepoint路径', trigger: 'blur'},{min:1,max:128,message:'Savepoint路径长度不能超过128个字符'}]">
											<el-input v-model="form.confFlink.savepointPath"
												placeholder="请输入Savepoint路径" size="small" maxlength="128"
												clearable></el-input>
										</el-form-item></el-col>
								</el-row>
							</el-card>
						</el-form>
					</el-scrollbar>
				</td>
			</tr>
		</table>
		<span slot="footer" class="dialog-footer">
			<el-button size="small" @click="closeWin">关 闭</el-button>
			<el-button size="small" type="primary" @click="onSubmit('formRef')">确 定</el-button>
		</span>
	</el-dialog>
</template>
<script>
	import {
		dialogMixin,
		dicts
	} from "@/mixins/mixins";
	export default {
		name: 'confForm',
		components: {

		},
		props: {

		},
		mixins: [dialogMixin, dicts],
		data() {
			return {
				defaultActive: 1,
				activeIndex: 1,
				rules: {},
				loading: false,
				dialogVisible: false,
				storeTypes: [],
				taskSchedulerTypes: [],
				form: {
					conf: {
						//主键
						confId: undefined,
						//配置名称
						confName: undefined,
						//默认配置
						isDefault: 0,
					},
					confBase: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//jdk路径
						jdkPath: undefined,
						//初始堆大小
						xms: 512,
						//最大堆大小
						xmx: 1024,
						//datax日志上报地址
						dataxLogService: undefined,
						//获取任务内容地址
						jobService: undefined,
						//开启集群
						isEnableCluster: 0,
						//任务调度方式
						taskSchedulerType: '2'
					},
					confYarn: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//yarn执行器路径
						yarnPath: undefined,
						//yarn程序主类
						yarnMainClass: undefined,
						//任务容器数量
						numContainers: 1,
						//每个任务容器的内存
						containerMemory: 1025,
						//每个任务容器的CPU核心数
						containerVcores: 1,
						//AM容器的内存
						masterMemory: 1024,
						//AM容器的CPU核心数
						masterVcores: 1,
						//优先级​
						priority: 10
					},
					confDatax: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//datax路径
						dataxPath: undefined,
						//桶名称
						bucketName: undefined,
						//脚本路径
						scriptPath: undefined,
						//datax_jvm
						dataxJvm: 1024,
						//datax_appname
						dataxAppName: 'EasyETLSync',
						//datax使用的队列
						dataxQueue: 'default',
						//任务组名称
						taskGroupName: 'EasyETLSync',
						//任务名称
						taskName: 'EasyETLSyncEngine',
						//任务驱动
						taskDriver: 'raw_exec',
						//任务类型
						jobType: 'batch',
						//数据中心
						datacenters: undefined,
						//CPU资源
						nomadCpu: 2000,
						//内存资源
						nomadMemory: 2048,
						dataxService: undefined
					},
					confSql: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//执行器路径
						executePath: undefined,
						//桶名称
						bucketName: undefined,
						//脚本路径
						scriptPath: undefined,
						//执行器初始堆大小
						executeXms: 512,
						//执行器最大堆大小
						executeXmx: 1024,
						//logback路径
						logbackPath: undefined,
						//依懒包路径
						libPath: undefined,
						//程序主类
						mainClass: undefined,
						//日志路径
						logPath: undefined,
						//执行器appname
						executeAppName: "EasyETLSqlExecute",
						//执行器使用的队列
						executeQueue: "default",
						//任务组名称
						taskGroupName: "EasyETLSqlExecute",
						//任务名称
						taskName: 'EasyETLSqlExecuteEngine',
						//任务驱动
						taskDriver: 'raw_exec',
						//任务类型
						jobType: 'batch',
						//数据中心
						datacenters: undefined,
						//CPU资源
						nomadCpu: undefined,
						//内存资源
						nomadMemory: undefined,
					},
					confGeneral: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//执行器路径
						executePath: undefined,
						//桶名称
						bucketName: undefined,
						//脚本路径
						scriptPath: undefined,
						//执行器初始堆大小
						executeXms: 512,
						//执行器最大堆大小
						executeXmx: 1024,
						//logback路径
						logbackPath: undefined,
						//依懒包路径
						libPath: undefined,
						//程序主类
						mainClass: undefined,
						//日志路径
						logPath: undefined,
						//执行器appname
						executeAppName: "EasyETLGeneralExecute",
						//执行器使用的队列
						executeQueue: "default",
						//任务组名称
						taskGroupName: "EasyETLGeneralExecute",
						//任务名称
						taskName: 'EasyETLGeneralExecuteEngine',
						//任务驱动
						taskDriver: 'raw_exec',
						//任务类型
						jobType: 'batch',
						//数据中心
						datacenters: undefined,
						//CPU资源
						nomadCpu: undefined,
						//内存资源
						nomadMemory: undefined,
					},
					confStore: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//存储方式
						storeType: undefined,
						//服务端点
						endpoint: undefined,
						//访问密钥
						accessKey: undefined,
						//hadoop用户
						hadoopUserName: undefined,
						//安全密钥
						secretKey: undefined,
						//开启认证1:开启kerberos认证hdfs有效
						isKerberos: 0,
						//身份标识hdfs有效
						principal: undefined,
						//身密钥文件hdfs有效
						keytab: undefined
					},
					confFlink: {
						//主键
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//Flink地址
						flinkAddress: undefined,
						//桶名称
						bucketName: undefined,
						//脚本路径
						scriptPath: undefined,
						//Checkpoint路径
						checkpointPath: undefined,
						//Savepoint路径
						savepointPath: undefined,
						enable: 1
					},
					confNomad: {
						id: undefined,
						//系统配置主表ID
						confId: undefined,
						//Nomad地址
						nomadAddress: undefined,
						//日志文件数
						maxFiles: 5,
						//日志文件大小
						maxFileSize: 100,
						//任务停止超时时间
						killTimeout: 30,
						//优先级
						priority: 50,
						isAuthEnabled: 0,
						token: undefined,
						namespace: undefined
					}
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
			//存储方式改变时,清空服务端点
			handleStoreTypeChange(val) {
				this.form.confStore.endpoint = undefined;
				this.form.confStore.accessKey = undefined;
				this.form.confStore.secretKey = undefined;
				this.form.confStore.hadoopUserName = undefined;
				this.form.confStore.isKerberos = 0;
				this.form.confStore.principal = undefined;
				this.form.confStore.keytab = undefined;
			},
			handleMenuSelect(index) {
				switch (parseInt(index)) {
					case 1:
						document.getElementById('baseContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 2:
						document.getElementById('yarnContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 3:
						document.getElementById('dataxContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 4:
						document.getElementById('sqlContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 5:
						document.getElementById('storeContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 6:
						document.getElementById('flinkContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 8:
						document.getElementById('generalContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
					case 7:
						document.getElementById('nomadContainer').scrollIntoView({
							behavior: 'smooth'
						});
						break;
				}
			},
			openWin() {
				const that = this;
				this.loading = false;
				if (this.form.conf.confId) {
					this.$ajax.get(this.getContentPath() + "/admin/etl/conf/getById", {
						"confId": this.form.conf.confId
					}).then(
						res => {
							this.loading = false;
							this.form.conf = {
								"confId": res.data.confId,
								"confName": res.data.confName
							};
							if (res.data.confYarn) {
								this.form.confYarn = res.data.confYarn;
							}
							if (res.data.confSql) {
								this.form.confSql = res.data.confSql;
							}
							if (res.data.confGeneral) {
								this.form.confGeneral = res.data.confGeneral;
							}
							if (res.data.confDatax) {
								this.form.confDatax = res.data.confDatax;
							}
							if (res.data.confBase) {
								this.form.confBase = res.data.confBase;
								this.form.confBase.taskSchedulerType = res.data.confBase.taskSchedulerType.toString();
							}
							if (res.data.confStore) {
								this.form.confStore = res.data.confStore;
								this.form.confStore.storeType = res.data.confStore.storeType.toString();
							}
							if (res.data.confFlink) {
								this.form.confFlink = res.data.confFlink;
							}
							if (res.data.confNomad) {
								this.form.confNomad = res.data.confNomad;
							}
						}).catch(err => {
						this.loading = false;
					});
				}
				this.initDict("STORE_TYPE", function(res) {
					that.storeTypes = res.data;
				}, function(error) {

				});
				this.initDict("TASK_SCHEDULER", function(res) {
					that.taskSchedulerTypes = res.data;
				}, function(error) {

				});

			},
			closeWin() {
				this.dialogVisible = false;
				this.clearValidate();
				this.form = this.$options.data().form;
			},
			getContentPath() {
				return this.$app.global.systemPath;
			},
			clearValidate() {
				this.$refs.formRef.clearValidate();
			},
			onSubmit(formName) {
				this.$refs[formName].validate((valid) => {
					if (valid) {
						this.loading = true;
						let form = {
							conf: JSON.stringify(this.form.conf),
							confDatax: JSON.stringify(this.form.confDatax),
							confSql: JSON.stringify(this.form.confSql),
							confGeneral: JSON.stringify(this.form.confGeneral),
							confYarn: JSON.stringify(this.form.confYarn),
							confBase: JSON.stringify(this.form.confBase),
							confStore: JSON.stringify(this.form.confStore),
							confFlink: JSON.stringify(this.form.confFlink),
							confNomad: JSON.stringify(this.form.confNomad)
						};
						this.$ajax.post(this.getContentPath() + "/admin/etl/conf/saveOrUpdate", form).then(
							res => {
								this.loading = false;
								const eventType = this.form.conf.confId == '' ? 1 : 2;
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
	.el-menu {
		height: 100%;
	}

	::v-deep .el-input-number {
		.el-input__inner {
			text-align: left;
		}
	}

	::v-deep .el-scrollbar__wrap {
		overflow-x: hidden;
	}
</style>