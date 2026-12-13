<template>
	<div>
		<!-- 演示帐号提示（浮动最顶层，登录页不显示） -->
		<div v-show="isReadOnly==1" class="demo-account-tip">
			<i class="el-icon-warning"></i>
			<span>当前帐号为演示帐号,不能进行保存删除操作!!</span>
		</div>
		<el-row>
			<el-col :span="3" class="log">
				<img src="~@/assets/logo.png" width="60">
			</el-col>
			<el-col :span="19">
				<el-menu :default-active="activeIndex" class="el-menu-demo" mode="horizontal"
					:background-color="menuBackgroundColor" :text-color="menuTextColor"
					:active-text-color="menuActiveTextColor">
					<el-menu-item index="0" key="0" @click="handleRouteIndex">工作空间</el-menu-item>
					<el-menu-item :index="`${index+1}`" v-for="(item,index) in headerMenus" :key="item.id"
						@click="handleRoute(item,`${index+1}`)">{{item.menuName}}</el-menu-item>
				</el-menu>
			</el-col>
			<el-col :span="2">
				<el-dropdown>
					<span class="el-dropdown-link">
						{{name}}<i class="el-icon-arrow-down el-icon--right"></i>
					</span>
					<el-dropdown-menu slot="dropdown">
						<el-dropdown-item @click.native="openPersonalCenter">个人中心</el-dropdown-item>
						<el-dropdown-item @click.native="loginOut">退出登陆</el-dropdown-item>
					</el-dropdown-menu>
				</el-dropdown>
			</el-col>
		</el-row>
		<personalCenter ref="personalCenter" dialogTitle="个人中心" dialogWidth="50%" dialogHeight="605px"
			:dialogTop="this.$store.state.global.dialogTop" @eventCallBack="eventCallBack" />
	</div>
</template>

<script>
	import {
		getHeaderMenus,
		setMenuIndex,
		getMenuIndex,
		getName,
		getReadOnly
	} from "@/utils/localStore.js";
	import {
		mapState
	} from 'vuex'
	import personalCenter from "../../../../admin/system/staff/module/personal_center.vue";
	export default {
		name: "headerContainer",
		components: {
			personalCenter
		},
		props: {

		},
		computed: {
			...mapState({
				menuBackgroundColor: state => state.global.menuBackgroundColor,
				menuTextColor: state => state.global.menuTextColor,
				menuActiveTextColor: state => state.global.menuActiveTextColor
			}),
		},
		data() {
			return {
				name: undefined,
				activeIndex: getMenuIndex(),
				headerMenus: getHeaderMenus(),
				menuBg: this.variables.menuBg,
				isReadOnly:1
			}
		},
		created() {
			this.isReadOnly = getReadOnly();
			this.name = getName();
		},
		methods: {

			handleRouteIndex() {
				setMenuIndex(0);
				this.$router.push({
					path: '/index'
				});
			},

			handleRoute(menu, index) {
				setMenuIndex(index);
				let params = {
					menuId: menu.id
				}
				this.$router.push({
					path: '/operation',
					query: params
				});
			},
			variables() {
				return variables;
			},
			openPersonalCenter() {
				this.$refs['personalCenter'].dialogVisible = true;
			},
			loginOut() {
				this.$store.dispatch('system/login/loginOut').then(res => {
					sessionStorage.removeItem("token");
					sessionStorage.removeItem("refreshToken");
					sessionStorage.removeItem("fileAccept");
					this.$router.push({
						"path": "/login"
					});
				}).catch(error => {

				});
			},
			eventCallBack(eventType) {
				this.$message({
					message: '个人信息修改成功!',
					type: 'success'
				});
			}
		}
	}
</script>

<style scoped>
	::v-deep .el-dropdown {
		height: 60px;
		line-height: 60px;
		color: #fff;
		cursor: pointer;
	}

	.demo-account-tip {
		position: fixed;
		top: 14px;
		left: 80%;
		transform: translateX(-50%);
		z-index: 999;
		display: flex;
		align-items: center;
		padding: 6px 18px;
		border-radius: 20px;
		background: linear-gradient(90deg, #fff7e6, #fff1d6);
		border: 1px solid #ffb400;
		color: #ad4e00;
		font-size: 13px;
		font-weight: 600;
		letter-spacing: 0.5px;
		box-shadow: 0 2px 12px rgba(255, 180, 0, 0.35);
		white-space: nowrap;
		animation: tip-blink 1.6s ease-in-out infinite;

		i {
			font-size: 16px;
			margin-right: 6px;
			color: #fa8c16;
		}
	}
</style>