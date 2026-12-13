<template>
	<el-drawer class="metadata-drawer" :title="dialogTitle" :visible.sync="dialogVisible" :size="dialogWidth" direction="rtl"
		:append-to-body="true" :wrapper-closable="false" @opened="openWin" @close="closeWin">
		<div class="metadata-container">
			<el-form :inline="true" :model="queryParams" size="small" class="metadata-toolbar">
				<el-form-item label="数据源">
					<el-input v-model="dbSourceName" size="small" disabled class="metadata-db-source-name"></el-input>
				</el-form-item>
				<el-form-item label="关键字">
					<el-input v-model="queryParams.searchKey" placeholder="表名/表备注" size="small" clearable
						class="metadata-search-key"></el-input>
				</el-form-item>
				<el-form-item>
					<el-button type="primary" size="small" icon="el-icon-refresh" @click="initTables">刷新表</el-button>
				</el-form-item>
				<el-form-item>
					<el-radio-group v-model="viewType" size="small" @change="handleViewChange">
						<el-radio-button label="list">列表视图</el-radio-button>
						<el-radio-button label="model">模型视图</el-radio-button>
					</el-radio-group>
				</el-form-item>
				<el-form-item>
					<span class="metadata-tip" v-if="viewType == 'list'">共 {{ filteredTables.length }} 张表</span>
					<span class="metadata-tip" v-else>共 {{ filteredTables.length }} 张表，展示前 {{ modelTables.length }} 张</span>
				</el-form-item>
			</el-form>

			<div class="metadata-body" ref="bodyRef">
				<!--列表视图: 默认显示库中的表, 点击"查看"用抽屉展示表字段-->
				<div v-show="viewType == 'list'" class="metadata-list">
					<el-table size="mini" border :data="filteredTables" :height="tableHeight" highlight-current-row
						v-loading="tableLoading" empty-text="暂无表数据">
						<el-table-column type="index" label="序号" width="55" align="center"></el-table-column>
						<el-table-column prop="tableName" label="表名" min-width="200" show-overflow-tooltip>
						</el-table-column>
						<el-table-column prop="tableComment" label="表备注" min-width="160" show-overflow-tooltip>
						</el-table-column>
						<el-table-column prop="platformTableComment" label="平台表备注" min-width="160"
							show-overflow-tooltip></el-table-column>
						<el-table-column prop="isEffective" label="是否有效" width="90" align="center">
							<template slot-scope="scope">
								<span :class="scope.row.isEffective == 0 ? 'metadata-invalid' : 'metadata-valid'">
									{{ scope.row.isEffective == 0 ? '无效' : '有效' }}
								</span>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="90" align="center" fixed="right">
							<template slot-scope="scope">
								<el-button type="text" size="small" @click="openColumnDrawer(scope.row)">查看</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>

				<!--模型视图: 每张表一张数据表卡片-->
				<div v-show="viewType == 'model'" class="metadata-model" @scroll="handleModelScroll">
					<div class="metadata-model-canvas">
						<div class="metadata-table-card" v-for="table in modelTables" :key="table.tableId"
							v-loading="isTableLoading(table.tableId)" element-loading-text="字段加载中"
							element-loading-spinner="el-icon-loading" element-loading-background="rgba(255, 255, 255, 0.7)">
							<div class="metadata-table-card__title">
								<div class="metadata-table-card__name"><span class="metadata-table-card__dot"></span>&lt;&lt;{{ table.tableName }}&gt;&gt;</div>
								<div class="metadata-table-card__comment">
									{{ table.tableComment || table.platformTableComment || '—' }}
								</div>
							</div>
							<div class="metadata-table-card__body">
								<div v-for="col in getColumns(table.tableId)" :key="col.columnId"
									class="metadata-table-card__row" :class="{ 'is-primary': col.isPrimaryKey == 1 }">
									<span class="metadata-col-name" :title="col.columnName">
										<i v-if="col.enableEmpty == 0" class="metadata-col-flag">&lt;M&gt;</i>
										<template v-if="col.isPrimaryKey == 1">&lt;&lt;{{ col.columnName }}&gt;&gt;</template>
										<template v-else>{{ col.columnName }}</template>
									</span>
									<span class="metadata-col-comment" :title="col.columnComment || col.platformColumnComment">
										{{ col.columnComment || col.platformColumnComment || '' }}
									</span>
									<span class="metadata-col-type" :title="formatColumnType(col)">
										{{ formatColumnType(col) }}
									</span>
									<span class="metadata-col-pk" v-if="col.isPrimaryKey == 1">&lt;pk&gt;</span>
								</div>
								<div v-if="!getColumns(table.tableId).length" class="metadata-table-card__empty">
									暂无字段数据
								</div>
							</div>
						</div>
					</div>
					<div v-if="filteredTables.length" class="metadata-model-more">
						{{ modelHasMore ? '向下滚动加载更多表' : '已加载全部 ' + filteredTables.length + ' 张表' }}
					</div>
					<div v-if="!modelTables.length" class="metadata-model-empty">暂无表数据</div>
				</div>
			</div>
			<div class="metadata-footer">
				<el-button size="small" @click="closeWin">关 闭</el-button>
			</div>
		</div>

		<!--内层表字段抽屉: 嵌套抽屉必须挂到 body-->
		<el-drawer class="metadata-column-drawer" :title="drawerTitle" :visible.sync="drawerVisible" direction="rtl" size="46%"
			:append-to-body="true" :wrapper-closable="true">
			<div class="metadata-drawer-content" v-loading="columnLoading">
				<div class="metadata-drawer-info">
					<span>表名：<b>{{ drawerTable ? drawerTable.tableName : '' }}</b></span>
					<span>表备注：{{ drawerTable ? (drawerTable.tableComment || '—') : '—' }}</span>
					<span>平台表备注：{{ drawerTable ? (drawerTable.platformTableComment || '—') : '—' }}</span>
					<span>共 {{ drawerColumns.length }} 个字段</span>
				</div>
				<el-table size="mini" border :data="drawerColumns" :height="drawerTableHeight"
					empty-text="暂无字段数据">
					<el-table-column type="index" label="序号" width="55" align="center"></el-table-column>
					<el-table-column prop="columnName" label="字段名" min-width="150" show-overflow-tooltip>
					</el-table-column>
					<el-table-column prop="columnComment" label="字段注释" min-width="110" show-overflow-tooltip>
					</el-table-column>
					<el-table-column prop="platformColumnComment" label="平台注释" min-width="110"
						show-overflow-tooltip></el-table-column>
					<el-table-column label="类型" min-width="120" show-overflow-tooltip>
						<template slot-scope="scope">{{ formatColumnType(scope.row) }}</template>
					</el-table-column>
					<el-table-column prop="isPrimaryKey" label="主键" width="60" align="center">
						<template slot-scope="scope">{{ scope.row.isPrimaryKey == 1 ? '是' : '' }}</template>
					</el-table-column>
					<el-table-column prop="enableEmpty" label="可为空" width="70" align="center">
						<template slot-scope="scope">{{ scope.row.enableEmpty == 0 ? '否' : '是' }}</template>
					</el-table-column>
				</el-table>
			</div>
		</el-drawer>
	</el-drawer>
</template>
<script>
	import {
		dialogMixin
	} from "@/mixins/mixins";
	export default {
		name: 'dbSourceMetadata',
		components: {

		},
		props: {

		},
		mixins: [dialogMixin],
		data() {
			return {
				//由调用方在打开弹窗前赋值
				dbSourceId: undefined,
				dbSourceName: '',
				//list:列表视图(默认) model:模型视图
				viewType: 'list',
				queryParams: {
					searchKey: ''
				},
				tables: [],
				//tableId -> 字段数组, 列表视图与模型视图共用缓存
				columnsMap: {},
				//抽屉: 当前查看的表与字段
				drawerVisible: false,
				drawerTable: null,
				drawerColumns: [],
				tableLoading: false,
				columnLoading: false,
				//模型视图: tableId -> 字段是否加载中
				modelColumnLoadingMap: {},
				//模型视图初始展示的表数量, 滚动到底部后按 modelPageSize 追加
				modelLimit: 60,
				modelPageSize: 30,
				//批量加载的批次号, 关闭弹窗/重新加载后废弃未完成的请求
				loadVersion: 0,
				tableHeight: 380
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
			window.addEventListener('resize', this.resizeTable);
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
			window.removeEventListener('resize', this.resizeTable);
		},
		watch: {
			'queryParams.searchKey'() {
				//关键字变化后重新从第一批开始展示, 并补加载新露出表的字段
				this.modelLimit = 60;
				if (this.viewType == 'model') {
					this.loadModelColumns();
				}
			}
		},
		computed: {
			//后端只支持精确匹配, 表数量不大时前端做模糊过滤更实用
			filteredTables() {
				let key = (this.queryParams.searchKey || '').trim().toLowerCase();
				let list = this.tables || [];
				if (!key) {
					return list;
				}
				return list.filter(item => {
					return [item.tableName, item.tableComment, item.platformTableComment].some(v =>
						String(v || '').toLowerCase().indexOf(key) > -1);
				});
			},
			modelTables() {
				return this.filteredTables.slice(0, this.modelLimit);
			},
			modelHasMore() {
				return this.modelTables.length < this.filteredTables.length;
			},
			drawerTitle() {
				return this.drawerTable ? ('表字段 - ' + (this.drawerTable.tableName || '')) : '表字段';
			},
			drawerTableHeight() {
				return Math.max(this.tableHeight, 300);
			}
		},
		methods: {
			openWin() {
				this.initTables();
				this.$nextTick(() => {
					this.resizeTable();
				});
			},
			closeWin() {
				this.dialogVisible = false;
				this.loadVersion++;
				this.tables = [];
				this.columnsMap = {};
				this.drawerVisible = false;
				this.drawerTable = null;
				this.drawerColumns = [];
				this.queryParams = this.$options.data().queryParams;
				this.viewType = 'list';
				this.modelLimit = 60;
				this.tableLoading = false;
				this.columnLoading = false;
				this.modelColumnLoadingMap = {};
			},
			resizeTable() {
				let body = this.$refs['bodyRef'];
				if (body && body.offsetHeight > 0) {
					this.tableHeight = body.offsetHeight - 2;
				}
			},
			handleViewChange(val) {
				//切换视图时收起字段抽屉, 避免遮挡模型视图
				this.drawerVisible = false;
				if (val == 'model') {
					this.loadModelColumns();
				}
				this.$nextTick(() => {
					this.resizeTable();
				});
			},
			/**
			 * 模型视图滚动到底部时追加下一批表, 并补加载新露出表的字段
			 */
			handleModelScroll(e) {
				let el = e.target;
				if (!this.modelHasMore || !el || el.scrollTop + el.clientHeight < el.scrollHeight - 60) {
					return;
				}
				this.modelLimit += this.modelPageSize;
				this.$nextTick(() => {
					this.loadModelColumns();
				});
			},
			/**
			 * 获取数据源下的表, 接口返回纯数组(无分页)
			 */
			initTables() {
				if (!this.dbSourceId) {
					this.$message.error('缺少数据源ID, 无法获取数据库元数据');
					return;
				}
				this.loadVersion++;
				this.tableLoading = true;
				this.modelColumnLoadingMap = {};
				this.$ajax.get(this.getContentPath() + "/admin/etl/dbSourceTable/queryDbSourceTables", {
					"dbSourceId": this.dbSourceId
				}).then(res => {
					this.tableLoading = false;
					this.tables = res.data || [];
					this.columnsMap = {};
					this.drawerVisible = false;
					this.drawerTable = null;
					this.drawerColumns = [];
					if (this.viewType == 'model') {
						this.loadModelColumns();
					}
				}).catch(err => {
					this.tableLoading = false;
				});
			},
			/**
			 * 点击"查看": 以抽屉方式展示该表的字段
			 */
			openColumnDrawer(row) {
				if (!row) {
					return;
				}
				this.drawerTable = row;
				this.drawerColumns = this.columnsMap[row.tableId] || [];
				this.drawerVisible = true;
				this.loadColumns(row);
			},
			/**
			 * 获取指定表的字段, 结果缓存到 columnsMap
			 * 注意: 该接口只传 tableId, 不能传 dbSourceId(后端按 columnType 过滤会查不到数据)
			 */
			loadColumns(table) {
				let tableId = table.tableId;
				if (this.columnsMap[tableId]) {
					return;
				}
				this.columnLoading = true;
				let that = this;
				this.$ajax.get(this.getContentPath() + "/admin/etl/dbSourceTableColumn/queryDbSourceTableColumn", {
					"tableId": tableId
				}).then(res => {
					this.columnLoading = false;
					let columns = res.data || [];
					that.$set(that.columnsMap, tableId, columns);
					if (that.drawerTable && that.drawerTable.tableId == tableId) {
						that.drawerColumns = columns;
					}
				}).catch(err => {
					this.columnLoading = false;
				});
			},
			/**
			 * 模型视图需要每张表的字段, 分批并发加载, 已缓存的表不会重复请求
			 */
			loadModelColumns() {
				let that = this;
				let tables = this.modelTables.filter(v => !that.columnsMap[v.tableId] && !that.modelColumnLoadingMap[v.tableId]);
				if (tables.length == 0) {
					return;
				}
				let version = ++this.loadVersion;
				let index = 0;
				let batchSize = 5;
				let loadBatch = function() {
					if (version != that.loadVersion) {
						return;
					}
					let batch = tables.slice(index, index + batchSize);
					if (batch.length == 0) {
						return;
					}
					index += batch.length;
					batch.forEach(table => that.$set(that.modelColumnLoadingMap, table.tableId, true));
					let tasks = batch.map(table => that.$ajax.get(
						that.getContentPath() + "/admin/etl/dbSourceTableColumn/queryDbSourceTableColumn", {
							"tableId": table.tableId
						}).then(res => {
							that.$set(that.columnsMap, table.tableId, res.data || []);
						}).catch(err => {
							that.$set(that.columnsMap, table.tableId, []);
						}).then(() => {
							that.$set(that.modelColumnLoadingMap, table.tableId, false);
						}));
					Promise.all(tasks).then(() => {
						loadBatch();
					});
				};
				loadBatch();
			},
			isTableLoading(tableId) {
				return !!this.modelColumnLoadingMap[tableId];
			},
			getColumns(tableId) {
				return this.columnsMap[tableId] || [];
			},
			formatColumnType(col) {
				let type = col.columnType || '';
				return type;
				
			},
			getContentPath() {
				return this.$app.global.systemPath;
			}
		}
	}
</script>
<style scoped="scoped">
	/*抽屉标题栏压缩, 减少顶部占用*/
	.metadata-drawer ::v-deep .el-drawer__header,
	.metadata-column-drawer ::v-deep .el-drawer__header {
		padding: 8px 18px;
		margin-bottom: 0;
	}

	.metadata-drawer ::v-deep .el-drawer__title,
	.metadata-column-drawer ::v-deep .el-drawer__title {
		font-size: 15px;
		line-height: 20px;
	}

	/*主抽屉内容区去掉默认内边距, 让容器撑满, 关闭按钮贴底*/
	.metadata-drawer ::v-deep .el-drawer__body {
		padding: 0;
		display: flex;
		flex-direction: column;
		overflow: hidden;
	}

	/*内层字段抽屉保留默认内边距*/
	.metadata-column-drawer ::v-deep .el-drawer__body {
		padding: 20px;
	}

	.metadata-container {
		display: flex;
		flex-direction: column;
		flex: 1 1 auto;
		height: 100%;
		min-height: 0;
		box-sizing: border-box;
		padding: 14px 18px 12px;
		background: linear-gradient(180deg, #fbfdff 0%, #f3f8fd 100%);
	}

	.metadata-toolbar {
		flex: none;
		padding: 10px 12px 2px;
		border: 1px solid #dde8f4;
		border-radius: 6px;
		background: linear-gradient(180deg, #ffffff 0%, #f4f9ff 100%);
		box-shadow: 0 1px 4px rgba(16, 78, 134, 0.06);
	}

	.metadata-toolbar ::v-deep .el-form-item {
		margin-bottom: 8px;
	}

	.metadata-db-source-name {
		width: 160px;
	}

	.metadata-search-key {
		width: 180px;
	}

	.metadata-tip {
		display: inline-block;
		padding: 3px 10px;
		font-size: 12px;
		line-height: 18px;
		color: #3c7fb8;
		background: #e8f3ff;
		border: 1px solid #cfe3f8;
		border-radius: 12px;
	}

	.metadata-body {
		flex: 1 1 auto;
		min-height: 0;
		margin: 10px 0;
	}

	.metadata-list {
		height: 100%;
	}

	.metadata-list ::v-deep .el-table {
		border-radius: 6px;
		box-shadow: 0 1px 6px rgba(16, 78, 134, 0.08);
	}

	.metadata-footer {
		flex: none;
		padding: 10px 0 0;
		text-align: center;
		border-top: 1px solid #e2eaf3;
	}

	/*表字段抽屉*/
	.metadata-drawer-content {
		padding: 0;
	}

	.metadata-drawer-info {
		display: flex;
		flex-wrap: wrap;
		gap: 6px 20px;
		padding: 0 0 10px;
		font-size: 12px;
		line-height: 20px;
		color: #606266;
	}

	.metadata-drawer-info b {
		color: #303133;
	}

	.metadata-valid {
		color: #00a755;
	}

	.metadata-invalid {
		color: #d93026;
	}

	/*模型视图: 白色网格画布 + 霓虹数据表卡片*/
	.metadata-model {
		position: relative;
		height: 100%;
		overflow: auto;
		box-sizing: border-box;
		border: 1px solid #dce8f4;
		border-radius: 6px;
		background-color: #ffffff;
		background-image:
			radial-gradient(circle, rgba(0, 160, 220, 0.18) 1px, transparent 1px),
			linear-gradient(rgba(0, 160, 220, 0.05) 1px, transparent 1px),
			linear-gradient(90deg, rgba(0, 160, 220, 0.05) 1px, transparent 1px);
		background-size: 18px 18px, 90px 90px, 90px 90px;
		box-shadow: inset 0 0 40px rgba(0, 140, 200, 0.04);
	}

	.metadata-model::-webkit-scrollbar {
		width: 8px;
		height: 8px;
	}

	.metadata-model::-webkit-scrollbar-thumb {
		background: rgba(0, 160, 220, 0.28);
		border-radius: 4px;
	}

	.metadata-model::-webkit-scrollbar-track {
		background: #f5f8fc;
	}

	.metadata-model-canvas {
		position: relative;
		display: flex;
		flex-wrap: wrap;
		align-content: flex-start;
		gap: 16px;
		padding: 16px;
	}

	.metadata-table-card {
		position: relative;
		flex: 0 0 320px;
		box-sizing: border-box;
		border: 1px solid #2c3e50;
		border-radius: 4px;
		background: #ffffff;
		box-shadow: 0 2px 10px rgba(44, 62, 80, 0.18);
		font-family: Consolas, Monaco, "Courier New", monospace;
		font-size: 12px;
		color: #1f2d3d;
		overflow: hidden;
		transition: transform 0.2s, box-shadow 0.2s;
	}

	/*四角科技感切角*/
	.metadata-table-card::before,
	.metadata-table-card::after {
		content: '';
		position: absolute;
		width: 10px;
		height: 10px;
		pointer-events: none;
	}

	.metadata-table-card::before {
		top: -1px;
		left: -1px;
		border-top: 2px solid #2c3e50;
		border-left: 2px solid #2c3e50;
	}

	.metadata-table-card::after {
		right: -1px;
		bottom: -1px;
		border-right: 2px solid #2c3e50;
		border-bottom: 2px solid #2c3e50;
	}

	.metadata-table-card:hover {
		z-index: 1;
		transform: translateY(-2px);
		box-shadow: 0 0 0 1px rgba(44, 62, 80, 0.12), 0 8px 20px rgba(44, 62, 80, 0.28);
	}

	.metadata-table-card__title {
		position: relative;
		padding: 7px 10px 7px 14px;
		text-align: left;
		background: #2c3e50;
		border-bottom: 1px solid rgba(255, 255, 255, 0.18);
	}

	.metadata-table-card__title::before {
		content: '';
		position: absolute;
		top: 0;
		bottom: 0;
		left: 0;
		width: 3px;
		background: #ffffff;
		box-shadow: 0 0 6px rgba(255, 255, 255, 0.5);
	}

	.metadata-table-card__name {
		font-weight: 700;
		letter-spacing: 0.3px;
		color: #ffffff;
		word-break: break-all;
	}

	.metadata-table-card__dot {
		display: inline-block;
		width: 6px;
		height: 6px;
		margin-right: 6px;
		border-radius: 50%;
		vertical-align: middle;
		background: #ffffff;
		box-shadow: 0 0 5px rgba(255, 255, 255, 0.7);
	}

	.metadata-table-card__comment {
		margin-top: 2px;
		font-size: 11px;
		color: #c8d6e5;
	}

	/*每张表卡片的字段列表独立滚动, 避免字段过多时卡片无限拉长*/
	.metadata-table-card__body {
		max-height: 300px;
		overflow-y: auto;
		overflow-x: hidden;
	}

	.metadata-table-card__body::-webkit-scrollbar {
		width: 6px;
	}

	.metadata-table-card__body::-webkit-scrollbar-thumb {
		background: rgba(44, 62, 80, 0.3);
		border-radius: 3px;
	}

	.metadata-table-card__body::-webkit-scrollbar-track {
		background: #f5f8fc;
	}

	.metadata-table-card__row {
		display: grid;
		grid-template-columns: minmax(0, 1.25fr) minmax(0, 0.9fr) minmax(0, 0.9fr) 30px;
		column-gap: 6px;
		align-items: center;
		padding: 2px 10px;
		line-height: 18px;
		border-bottom: 1px dashed rgba(44, 62, 80, 0.18);
		transition: background 0.15s;
	}

	.metadata-table-card__row:nth-child(even) {
		background: rgba(44, 62, 80, 0.04);
	}

	.metadata-table-card__row:hover {
		background: linear-gradient(90deg, rgba(44, 62, 80, 0.08), transparent);
	}

	.metadata-table-card__row.is-primary {
		background: linear-gradient(90deg, rgba(43, 108, 176, 0.12), transparent);
	}

	.metadata-table-card__row.is-primary .metadata-col-name {
		font-weight: 700;
		color: #2b6cb0;
	}

	.metadata-col-name,
	.metadata-col-comment,
	.metadata-col-type {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.metadata-col-name {
		color: #1f2d3d;
	}

	.metadata-col-comment {
		color: #606266;
	}

	.metadata-col-type {
		color: #0086a8;
		font-size: 11px;
		text-align: right;
	}

	.metadata-col-flag {
		margin-right: 2px;
		font-size: 10px;
		font-style: normal;
		color: #e06a3f;
	}

	.metadata-col-pk {
		color: #2b6cb0;
		font-weight: 700;
		font-size: 10px;
		text-align: right;
	}

	.metadata-table-card__empty,
	.metadata-model-empty {
		padding: 14px 10px;
		text-align: center;
	}

	.metadata-table-card__empty {
		color: #909399;
	}

	.metadata-model-empty {
		padding-top: 40px;
		color: #909399;
	}

	.metadata-model-more {
		padding: 6px 0 18px;
		text-align: center;
		font-size: 12px;
		color: #909399;
	}
</style>
