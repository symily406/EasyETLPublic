<template>
	<div class="app-container" ref="appContainerRef">
		<div class="system-split-container">
			<div class="org-tree-pane" ref="orgPaneRef">
				<el-table ref="orgTreeTableRef" size="mini" border :data="orgTreeData" :height="orgTreeHeight" style="cursor: pointer;"
					:header-cell-style="{textAlign:'center',cursor:'default'}" v-loading="orgTreeLoading"
					:tree-props="{children: 'children',hasChildren: 'hasChildren'}" default-expand-all row-key="id"
					highlight-current-row @row-click="handleOrgNodeClick">
					<el-table-column prop="fullName" label="机构名称">
						<template slot-scope="scope">
							<span>{{scope.row.name}}</span>
							<el-tag size="mini" v-if="scope.row.isOrg==1">企业</el-tag>
							<el-tag type="success" size="mini" v-if="scope.row.isOrg==2">部门</el-tag>
						</template>
					</el-table-column>
				</el-table>
			</div>
			<div class="list-pane" ref="listPaneRef">
				<eHeader ref="headerContainerRef" :queryParams="queryParams" @searchPage="searchPage" @refreshPage="refreshPage"
					@add="add" @batchDelete="batchDelete" />
				<el-table size="mini" border :data="tableData" :height="tableHeight"
					:header-cell-style="{textAlign:'center'}"
					v-loading="loading" @selection-change="handleSelectionChange">
					<el-table-column type="selection" width="40" align="center" fixed="left">
					</el-table-column>
					<el-table-column prop="dutyName" label="岗位名称" min-width="100">
						<template slot-scope="scope">
							{{scope.row.dutyName}}
						</template>
					</el-table-column>
					<el-table-column prop="companyId" label="归属企业" min-width="110">
						<template slot-scope="scope">
							{{scope.row.companyName}}
						</template>
					</el-table-column>
					<el-table-column prop="orgId" label="归属机构" min-width="110">
						<template slot-scope="scope">
							{{scope.row.orgName}}
						</template>
					</el-table-column>
					<el-table-column prop="addTime" label="添加时间" min-width="140" align="center">
						<template slot-scope="scope">
							{{scope.row.addTime}}
						</template>
					</el-table-column>
					<el-table-column label="配置" min-width="130">
						<template slot-scope="scope">
							<span style="color: #F56C6C; padding-right: 5px;">{{scope.row.allowEdit==1?'可编辑':'锁定'}}</span>
							<span style="color: #409EFF; padding-right: 5px;">{{scope.row.allowDelete==1?'可删除':'不可删'}}</span>
							<span style="color: #E6A23C;">{{scope.row.enable==1?'启用':'未启用'}}</span>
						</template>
					</el-table-column>
					<el-table-column fixed="right" label="操作" min-width="100" align="center">
						<template slot-scope="scope">
							<el-button @click.native.prevent="editRow(scope.$index)" type="text" size="small"
								v-if="scope.row.allowEdit==1" v-has-permi="'admin:system:duty:edit'">
								修改
							</el-button>
							<el-button @click.native.prevent="deleteRow(scope.$index)" type="text" size="small"
								v-if="scope.row.allowDelete==1" v-has-permi="'admin:system:duty:getById'">
								删除
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				<ePage :page="page" @handleSizeChange="handleSizeChange" @handleCurrentChange="handleCurrentChange"/>
			</div>
		</div>
		<eForm ref="eFormRef" dialogTitle="添加岗位" dialogWidth="600px" dialogHeight="250px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
		<edit ref="editRef" dialogTitle="修改岗位" dialogWidth="600px" dialogHeight="250px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
	</div>
</template>
<script>
	import { indexMixin } from "@/mixins/mixins";
	import eHeader from './module/header';
	import eForm from './module/form';
	import edit from './module/edit';
	import ePage from "@/components/page/page";
	export default {
		name: 'dutyIndex',
		components: {
			eHeader,
			eForm,
			edit,
			ePage
		},
		props: {

		},
		mixins: [indexMixin],
		data() {
			return {
				queryParams: {
					//岗位名称
					dutyName: '',
					//查询归属企业
					queryCompanyId: '',
					//查询归属机构
					queryOrgId: null,
					//机构类型(1:企业 2:部门)
					orgType: null
				},
				orgTreeData: [],
				orgTreeLoading: false,
				orgTreeHeight: 400,
				currentOrgId: null
			}
		},
		mounted() {
			this.$nextTick(() => {
				this.initTableHeight();
				this.initOrgTreeHeight();
			});
		},
		created() {
			window.addEventListener('resize', this.initTableHeight);
			window.addEventListener('resize', this.initOrgTreeHeight);

			this.initOrgTree();
			this.initData(this.queryParams);
		},
		destroyed() {
			window.removeEventListener('resize', this.initTableHeight);
			window.removeEventListener('resize', this.initOrgTreeHeight);
		},
		methods: {
			initOrgTree() {
				this.orgTreeLoading = true;
				this.$ajax.get(this.getContentPath() + "/admin/system/org/queryPage", {}).then(res => {
					this.orgTreeLoading = false;
					this.orgTreeData = res.data || [];
				}).catch(error => {
					this.orgTreeLoading = false;
				});
			},
			handleOrgNodeClick(row) {
				if (!row) {
					return;
				}
				if (this.currentOrgId === row.id) {
					this.cancelOrgSelect();
					return;
				}
				this.currentOrgId = row.id;
				this.queryParams.queryCompanyId = row.companyId || '';
				this.queryParams.queryOrgId = row.isOrg == 2 ? row.id : null;
				this.queryParams.orgType = row.isOrg;
				this.page.pageNumber = 1;
				this.initData(this.queryParams);
			},
			cancelOrgSelect() {
				this.currentOrgId = null;
				this.queryParams.queryCompanyId = '';
				this.queryParams.queryOrgId = null;
				this.queryParams.orgType = null;
				if (this.$refs['orgTreeTableRef']) {
					this.$refs['orgTreeTableRef'].setCurrentRow();
				}
				this.page.pageNumber = 1;
				this.initData(this.queryParams);
			},
			clearOrgFilter() {
				this.cancelOrgSelect();
			},
			initData(queryParams) {
				this.loading = true;
				this.$ajax.get(this.getContentPath() + "/admin/system/duty/queryPage", this.addPageParam(queryParams, this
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
				this.currentOrgId = null;
				if (this.$refs['orgTreeTableRef']) {
					this.$refs['orgTreeTableRef'].setCurrentRow();
				}
				this.initData(this.queryParams);
			},
			searchPage() {
				this.initData(this.queryParams);
			},
			add() {
				this.$refs['eFormRef'].dialogVisible = true;
			},
			editRow(index) {
				const row = this.tableData[index];
				if (row.allowEdit == 0) {
					this.$message.error('当前岗位管理不能修改!');
					return false;
				}
				this.$refs['editRef'].edit(row);
			},
			deleteRow(index) {
				const row = this.tableData[index];
				if (row.allowDelete == 0) {
					this.$message.error('当前岗位管理不能删除!');
					return false;
				}
				this.$confirm('您确定是否删除一行岗位管理吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() + "/admin/system/duty/deleteById", {
						"dutyId": row
							.dutyId
					}).then(
						res => {
							this.eventCallBack(3);
						}).catch(err => {

					});
				}).catch((error) => {

				});
			},
			batchDelete() {
				if (this.selectData.length == 0) {
					this.$message.error('请选择要一行要删除的岗位管理!');
					return;
				}
				let allowDelete = true;
				let dutyIds = [];
				this.selectData.forEach(item => {
					if (item.allowDelete == 0) {
						allowDelete = false;
					}
					dutyIds.push(item.dutyId);
				});
				if (allowDelete == 0) {
					this.$message.error('选中的岗位管理有不能被删除的!');
					return false;
				}
				this.$confirm('您确定是否删除选中岗位管理吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() +
							"/admin/system/duty/batchDeleteById", { "dutyIds": dutyIds.join(",") })
						.then(res => {
							this.eventCallBack(3);
						}).catch(err => {

						});
				}).catch((error) => {

				});
			},
			eventCallBack(eventType) {
				switch (eventType) {
					case 1: //添加
						this.refreshPage();
						this.$message({
							message: '岗位管理添加成功!',
							type: 'success'
						});
						break;
					case 2: //修改
						this.reloadPage();
						this.$message({
							message: '岗位管理修改成功!',
							type: 'success'
						});
						break;
					case 3: //删除
						this.reloadPage();
						this.$message({
							message: '岗位管理删除成功!',
							type: 'success'
						});
						break;
				}
			},
			handleSelectionChange(data) {
				this.selectData = data;
			},
			handleSizeChange() {

			},
			handleCurrentChange() {

			},
			initTableHeight() {
				const pane = this.$refs['listPaneRef'];
				const header = this.$refs['headerContainerRef'].$el;
				if (pane && pane.offsetHeight) {
					this.tableHeight = pane.offsetHeight - header.offsetHeight - 50;
				}
			},
			initOrgTreeHeight() {
				const pane = this.$refs['orgPaneRef'];
				const header = this.$refs['orgTreeHeaderRef'];
				if (pane && pane.offsetHeight) {
					this.orgTreeHeight = pane.offsetHeight - (header ? header.offsetHeight : 0) - 5;
				}
			},
			getContentPath() {
				return this.$app.global.systemPath;
			}
		}
	}
</script>
<style scoped="scoped">
	.system-split-container {
		display: flex;
		height: 100%;
		overflow: hidden;
	}
	.org-tree-pane {
		width: 260px;
		flex: 0 0 260px;
		display: flex;
		flex-direction: column;
		overflow: hidden;
		padding-right: 5px;
		border-right: 1px solid #e4e7ed;
	}
	.org-tree-header {
		height: 30px;
		line-height: 30px;
		padding: 0 2px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		font-size: 13px;
		font-weight: bold;
	}
	.list-pane {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		overflow: hidden;
		padding-left: 5px;
	}
</style>
