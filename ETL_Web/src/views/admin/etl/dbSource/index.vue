<template>
	<div class="app-container" ref="appContainerRef">
		<eHeader ref="headerContainerRef" :queryParams="queryParams" @searchPage="searchPage" @refreshPage="refreshPage"
			@add="add" @batchDelete="batchDelete" />
		<el-table size="mini" border :data="tableData" :height="tableHeight"
			:style="{width:this.$store.state.global.tableWidth+'px'}" :header-cell-style="{textAlign:'center'}"
			v-loading="loading">
			<el-table-column prop="dbSourceName" label="数据源名称" width="180">
				<template slot-scope="scope">
					{{scope.row.dbSourceName}}
				</template>
			</el-table-column>
			<el-table-column prop="sourceTypeName" label="类型" width="100">
				<template slot-scope="scope">
					{{scope.row.sourceTypeName}}
				</template>
			</el-table-column>
			<el-table-column prop="description" label="描述" width="200">
				<template slot-scope="scope">
					{{scope.row.description}}
				</template>
			</el-table-column>
			<el-table-column prop="jdbcUrl" label="连接信息">
				<template slot-scope="scope">
					<div v-if="scope.row.sourceType!=$ExecuteTaskType.Enum.FLINK_SQL"><span class="connect-text">jdbcUrl：</span>{{scope.row.jdbcUrl}}</div>
					<div v-if="scope.row.sourceType==$ExecuteTaskType.Enum.FLINK_SQL"><span class="connect-text">SQL Gateway：</span>{{scope.row.jdbcUrl}}</div>
					<div v-if="scope.row.sourceType==$ExecuteTaskType.Enum.FLINK_SQL"><span class="connect-text">JobManager REST：</span>{{scope.row.jobmanagerRest}}</div>
					<div v-if="scope.row.sourceType==$ExecuteTaskType.Enum.SYNC||scope.row.sourceType==$ExecuteTaskType.Enum.SQL"><span class="connect-text">用户名：</span>{{scope.row.userName}}</div>
					<div v-if="scope.row.sourceType==$ExecuteTaskType.Enum.SPARK_SQL"><span class="connect-text">defaultFS：</span>{{scope.row.defaultFs}}</div>
					<div v-if="scope.row.sourceTypeCode==$DB.Enum.ICEBERG_REST">
						<div><span class="connect-text">url：</span>{{scope.row.icebergUrl}}</div>
						<div><span class="connect-text">warehouse：</span>{{scope.row.warehouse}}</div>
						<div><span class="connect-text">s3Endpoint：</span>{{scope.row.s3Endpoint}}</div>
						<div><span class="connect-text">s3Region：</span>{{scope.row.s3Region}}</div>
					</div>
					<div><span class="connect-text">驱&nbsp;&nbsp;&nbsp;&nbsp;动：</span>{{scope.row.jdbcDrive}}</div>
				</template>
			</el-table-column>

			<el-table-column prop="isConn" label="连接状态" width="100" align="center">
				<template slot-scope="scope">
					<p v-show="scope.row.isConn==1"><i class="el-icon-success connect-succed"></i>成功</p>
					<p v-show="scope.row.isConn==-1"><i class="el-icon-error connect-error"></i>失败</p>
				</template>
			</el-table-column>
			<el-table-column prop="quoteNum" label="引用次数" width="100" align="center">
				<template slot-scope="scope">
					{{scope.row.quoteNum}}
				</template>
			</el-table-column>
			<el-table-column prop="updateTime" label="修改时间" width="150" align="center">
				<template slot-scope="scope">
					{{scope.row.updateTime}}
				</template>
			</el-table-column>
			<el-table-column fixed="right" label="操作" width="210" align="center">
				<template slot-scope="scope">
					
					<el-button @click.native.prevent="editRow(scope.$index)" type="text" size="small"
						v-if="scope.row.allowEdit==1" v-has-permi="'admin:etl:sourceType:dbSource:edit'">
						编辑
					</el-button>
					<el-button @click.native.prevent="deleteRow(scope.$index)" type="text" size="small"
						v-if="scope.row.allowDelete==1" v-has-permi="'admin:etl:sourceType:dbSource:getById'">
						删除
					</el-button>
					<el-button @click.native.prevent="showMetadata(scope.row)" type="text" size="small">
						元数据
					</el-button>
				</template>
			</el-table-column>
		</el-table>
		<ePage :page="page" @handleSizeChange="handleSizeChange" @handleCurrentChange="handleCurrentChange"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
		<edit ref="editRef" dialogTitle="修改数据源" dialogWidth="1000px" dialogHeight="600px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
		<eAddDbSource ref="eAddDbSourceRef" dialogTitle="添加数据源" dialogWidth="1000px" dialogHeight="600"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
		<eMetadata ref="metadataRef" dialogTitle="数据库元数据" dialogWidth="90%" />
	</div>
</template>
<script>
	import { indexMixin } from "@/mixins/mixins";
	import ePage from "@/components/page/page";
	import eHeader from './module/header';
	import edit from './module/edit';
	import eAddDbSource from './module/addDbSource';
	import eMetadata from './module/dbSourceMetadata';
	export default {
		name: 'dbSourceIndex',
		components: {
			ePage,
			eHeader,
			edit,
			eAddDbSource,
			eMetadata
		},
		props: {

		},
		mixins: [indexMixin],
		data() {
			return {
				queryParams: {
					searchKey: '',
					sourceTypeId:''
				}
			}
		},
		mounted() {
			this.$nextTick(() => {
				this.initTableHeight();
			});
		},
		created() {
			window.addEventListener('resize', this.initTableHeight);

			this.initData(this.queryParams);
		},
		destroyed() {
			window.removeEventListener('resize', this.initTableHeight)
		},
		methods: {
			initData(queryParams) {
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/etl/dbSource/queryPage", this.addPageParam(
					queryParams, this
					.page)).then(res => {
					this.loading = false;
					this.page = this.$app.extend(this.page, this.$app.setPage(res.data));
					this.tableData = res.data.records;
				}).catch(error => {
					this.loading = false;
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
			add() {
				this.$refs['eAddDbSourceRef'].dialogVisible = true;
			},
			showMetadata(row) {
				let ref = this.$refs['metadataRef'];
				ref.dbSourceId = row.dbSourceId;
				ref.dbSourceName = row.dbSourceName;
				ref.dialogVisible = true;
			},
			editRow(index) {
				const row = this.tableData[index];
				if (row.allowEdit == 0) {
					this.$message.error('当前数据源不能修改!');
					return false;
				}
				this.$refs['editRef'].edit(row);
			},
			deleteRow(index) {
				const row = this.tableData[index];
				if (row.allowDelete == 0) {
					this.$message.error('当前数据源不能删除!');
					return false;
				}
				this.$confirm('您确定是否删除一行数据源吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() +
						"/admin/etl/dbSource/deleteById", { "dbSourceId": row.dbSourceId }).then(
						res => {
							this.eventCallBack(3);
						}).catch(err => {

					});
				});
			},
			batchDelete() {
				if (this.selectData.length == 0) {
					this.$message.error('请选择要一行要删除的数据源!');
					return;
				}
				let allowDelete = true;
				let dbSourceIds = [];
				this.selectData.forEach(item => {
					if (item.allowDelete == 0) {
						allowDelete = false;
					}
					dbSourceIds.push(item.dbSourceId);
				});
				if (allowDelete == 0) {
					this.$message.error('选中的数据源有不能被删除的!');
					return false;
				}
				this.$confirm('您确定是否删除选中数据源吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() +
							"/admin/etl/dbSource/batchDeleteById", {
								"dbSourceIds": dbSourceIds.join(
									",")
							})
						.then(res => {
							this.eventCallBack(3);
						}).catch(err => {

						});
				});
			},
			eventCallBack(eventType) {
				switch (eventType) {
					case 1: //添加
						this.refreshPage();
						this.$message({
							message: '数据源添加成功!',
							type: 'success'
						});
						break;
					case 2: //修改
						this.reloadPage();
						this.$message({
							message: '数据源修改成功!',
							type: 'success'
						});
						break;
					case 3: //删除
						this.reloadPage();
						this.$message({
							message: '数据源删除成功!',
							type: 'success'
						});
						break;
				}
			},
			initTableHeight() {
				this.tableHeight = this.$refs['appContainerRef'].offsetHeight - this.$refs['headerContainerRef'].$el
					.offsetHeight - 50;
			},
			getContentPath() {
				return this.$app.global.systemPath;
			}
		}
	}
</script>
<style scoped="scoped">
	.connect-succed {
		color: #00A755;
	}

	.connect-error {
		color: ff0000;
	}

	.connect-text {
		color: #999999;
	}
</style>