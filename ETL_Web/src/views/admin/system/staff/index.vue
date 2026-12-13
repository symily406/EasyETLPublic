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
					<el-table-column prop="userName" label="用户名" min-width="90">
						<template slot-scope="scope">
							{{scope.row.userName}}
						</template>
					</el-table-column>
					<el-table-column prop="name" label="用户姓名" min-width="90">
						<template slot-scope="scope">
							{{scope.row.name}}
						</template>
					</el-table-column>
					<el-table-column prop="sex" label="性别" min-width="60" align="center">
						<template slot-scope="scope">
							{{scope.row.sex=='1'?'男':'女'}}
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
					<el-table-column prop="loginNum" label="登陆次数" min-width="80" align="center">
						<template slot-scope="scope">
							{{scope.row.loginNum}}
						</template>
					</el-table-column>
					<el-table-column prop="expireTime" label="过期时间" min-width="130" align="center">
						<template slot-scope="scope">
							{{scope.row.expireTime}}
						</template>
					</el-table-column>
					<el-table-column prop="isLock" label="锁定" min-width="120" align="center">
						<template slot-scope="scope">
							<el-switch v-model="scope.row.lock" active-color="#ff4949" inactive-color="#13ce66" size="small"
								inactive-value="0" active-value="1" inactive-text="正常" active-text="锁定"
								@change="modifyUserLock(scope.$index)"></el-switch>
						</template>
					</el-table-column>

					<el-table-column prop="addTime" label="添加时间" min-width="130" align="center">
						<template slot-scope="scope">
							{{scope.row.addTime}}
						</template>
					</el-table-column>
					<el-table-column fixed="right" label="操作" min-width="150" align="center">
						<template slot-scope="scope">
							<el-button @click.native.prevent="editRow(scope.$index)" type="text" size="small"
								v-has-permi="'admin:system:staff:edit'">
								修改
							</el-button>
							<el-button @click.native.prevent="modifyPassword(scope.$index)" type="text" size="small"
								v-has-permi="'admin:system:staff:edit'">
								修改密码
							</el-button>
							<el-button @click.native.prevent="deleteRow(scope.$index)" type="text" size="small"
								v-has-permi="'admin:system:staff:getById'">
								删除
							</el-button>

						</template>
					</el-table-column>
				</el-table>
				<ePage :page="page" @handleSizeChange="handleSizeChange" @handleCurrentChange="handleCurrentChange"/>
			</div>
		</div>
		<eForm ref="eFormRef" dialogTitle="添加用户" dialogWidth="50%" dialogHeight="605px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
		<edit ref="editRef" dialogTitle="修改用户" dialogWidth="50%" dialogHeight="605px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />

		<modifyPassword ref="modifyPasswordRef" dialogTitle="修改密码" dialogWidth="500px" dialogHeight="200px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
	</div>
</template>
<script>
	import { indexMixin } from "@/mixins/mixins";
	import ePage from "@/components/page/page";
	import eHeader from './module/header';
	import eForm from './module/form';
	import edit from './module/edit';
	import modifyPassword from './module/modify_password';
	export default {
		name: 'staffIndex',
		components: {
			ePage,
			eHeader,
			eForm,
			edit,
			modifyPassword
		},
		props: {

		},
		mixins: [indexMixin],
		data() {
			return {
				queryParams: {
					//用户名
					userName: '',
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
				this.$ajax.get(this.getContentPath() + "/admin/system/staff/queryPage", this.addPageParam(queryParams, this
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
					this.$message.error('当前用户不能修改!');
					return false;
				}
				this.$refs['editRef'].edit(row);
			},
			deleteRow(index) {
				const row = this.tableData[index];
				if (row.allowDelete == 0) {
					this.$message.error('当前用户不能删除!');
					return false;
				}
				this.$confirm('您确定是否删除一行用户吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() + "/admin/system/staff/deleteById", {
						"staffId": row
							.staffId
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
					this.$message.error('请选择要一行要删除的用户!');
					return;
				}
				let allowDelete = true;
				let staffIds = [];
				this.selectData.forEach(item => {
					if (item.allowDelete == 0) {
						allowDelete = false;
					}
					staffIds.push(item.staffId);
				});
				if (allowDelete == 0) {
					this.$message.error('选中的用户有不能被删除的!');
					return false;
				}
				this.$confirm('您确定是否删除选中用户吗?<br>该操作不可恢复!!', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning',
					dangerouslyUseHTMLString: true
				}).then(() => {
					this.$ajax.get(this.getContentPath() +
							"/admin/system/staff/batchDeleteById", { "staffIds": staffIds.join(",") })
						.then(res => {
							this.eventCallBack(3);
						}).catch(err => {

						});
				}).catch((error) => {

				});
			},
			initCompany() {
				this.$ajax.get(this.getContentPath() +
						"/admin/system/company/queryCompanyDropDown", {})
					.then(res => {

					}).catch(err => {

					});
			},
			modifyUserLock(index) {
				const row = this.tableData[index];
				if (row.isLock == 1) {
					row.isLock = 0;
				} else {
					row.isLock = 1;
				}
				this.$ajax.get(this.getContentPath() +
						"/admin/system/staff/modifyUserLock", { "staffId": row.staffId, "isLock": row.isLock })
					.then(res => {

					}).catch(err => {

					});
			},
			modifyPassword(index) {
				const row = this.tableData[index];
				const modifyPassword = this.$refs['modifyPasswordRef'];
				modifyPassword.form.staffId = row.staffId;
				modifyPassword.dialogVisible = true;
			},
			eventCallBack(eventType) {
				switch (eventType) {
					case 1: //添加
						this.refreshPage();
						this.$message({
							message: '用户添加成功!',
							type: 'success'
						});
						break;
					case 2: //修改
						this.reloadPage();
						this.$message({
							message: '用户修改成功!',
							type: 'success'
						});
						break;
					case 3: //删除
						this.reloadPage();
						this.$message({
							message: '用户删除成功!',
							type: 'success'
						});
						break;
					case 20: //修改密码
						this.$message({
							message: '密码修改成功!',
							type: 'success'
						});
						break;
				}
			},
			handleSelectionChange(data) {
				this.selectData = data;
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
