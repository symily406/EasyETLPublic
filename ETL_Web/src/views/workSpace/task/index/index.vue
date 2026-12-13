<template>
	<div @click="hideTreeMenu">
		<el-container class="task-index-container">
			<table border="0" width="100%" cellspacing="0" callpadding="0">
				<tr>
					<td colspan="2" height="60">
						<workSpaceHeaderContainer ref="workSpaceHeaderContainerRef" class="header-container"
							@menuRoute="menuRoute">
						</workSpaceHeaderContainer>
					</td>
				</tr>
				<tr>
					<td class="bg-white" valign="top">
						<ResizeSplitPane ref="resizeSplitPanleRef" split-to="columns" :allow-resize="true"
							resizerColor="#2C3E50" :resizerBorderThickness="1" resizerBorderColor="#2C51DC"
							:resizerThickness="4" primary="first" :step="panelStep" :size="defaultSize"
							:min-size="minSize" :max-size="maxSize" @onMouseDown="onMouseDown" @onMouseUp="onMouseUp">
							<template slot="firstPane">
								<workSpaceSidebarContainer ref="workSpaceSidebarContainerRef"
									@sidebarCallBack="sidebarCallBack" @openTaskNavbar="openTaskNavbar"
									class="task-sidebar-container first-pane">
								</workSpaceSidebarContainer>
							</template>
							<template slot="secondPane">
								<table border="0" width="100%" cellspacing="0" callpadding="0">
									<tr>
										<td>
											<workSpaceNavbar ref="workSpaceNavbarRef" @openTaskContent="openTaskContent"
												class="task-nav-container"></workSpaceNavbar>
										</td>
									</tr>
									<tr>
										<td>
											<workSpaceMainContainer ref="workSpaceMainContainerRef"
												class="taks-main-container" @pageChange="pageChange">
											</workSpaceMainContainer>
										</td>
									</tr>
								</table>
							</template>
						</ResizeSplitPane>
					</td>
				</tr>
			</table>
		</el-container>
		<eTaskCompare ref="eTaskCompareRef" dialogTitle="版本对比" dialogWidth="100%"
			:dialogTop="this.$store.state.global.dialogTop" @rollBack="taskInfoRollBack" />
	</div>
</template>
<script>
import {
	mapState
} from 'vuex'
import workSpaceHeaderContainer from "./modules/header/header.vue";
import workSpaceSidebarContainer from "./modules/sidebar/index.vue";
import workSpaceMainContainer from "./modules/main/main.vue";
import workSpaceNavbar from "./modules/navbar/index.vue";
import ResizeSplitPane from "@/components/SplitPanle/ResizeSplitPane";
import eTaskCompare from "../../../admin/etl/projectTask/taskCompare";
export default {
	name: "workSpaceIndex",
	components: {
		workSpaceHeaderContainer,
		workSpaceSidebarContainer,
		workSpaceMainContainer,
		workSpaceNavbar,
		ResizeSplitPane,
		eTaskCompare
	},
	props: {

	},
	computed: {
		...mapState({
			sideBarWidth: state => state.global.sideBarWidth
		}),
		taskMenuShow: {
			get() {
				return this.$store.state.global.taskMenuShow
			},
			set(val) {
				this.$store.commit("global/global/setTaskMenuShow", val)
			}
		}
	},
	watch: {

	},
	data() {
		return {
			defaultSize: Number(this.$store.state.global.sideBarWidth),
			minSize: Number(this.$store.state.global.sideBarWidth),
			maxSize: Number(this.$store.state.global.sideBarWidth) + 300,
			panelStep: 0,
			orientation: 'horizontal', // 可以设置为 'horizontal' 或 'vertical'
		};
	},
	beforeCreate() {
		document.querySelector("html").setAttribute("style", "background: #fff;");
		document.querySelector("body").setAttribute("style", "background: #fff;");
	},
	created() {
		this.$store.commit("global/global/setTableWidth");
		window.addEventListener('resize', this.pageResize);
	},
	destroyed() {
		window.removeEventListener('resize', this.pageResize)
	},
	beforeMount() {

	},
	mounted() {
		window.openTaskCompare = this.openTaskCompare;
		this.$nextTick(() => {
			this.pageResize();
		});
	},
	methods: {
		pageChange(param) {
			const menus = this.$refs['workSpaceHeaderContainerRef'].getMenus();
			console.log(menus);
			const menu = menus[param.tabIndex];
			if (menu) {
				this.$refs['workSpaceHeaderContainerRef'].setActiveIndex(menu.projectWorkSpaceId);
				const params = {
					projectId: menu.projectId,
					projectWorkSpaceId: menu.projectWorkSpaceId,
					workSpaceType: menu.workSpaceType
				};
				this.menuRoute(params);
			}
		},
		hideTreeMenu() {
			this.taskMenuShow = false;
		},
		menuRoute(param) {
			this.$refs['workSpaceSidebarContainerRef'].projectId = param.projectId;
			this.$refs['workSpaceSidebarContainerRef'].projectWorkSpaceId = param.projectWorkSpaceId;
			this.$refs['workSpaceSidebarContainerRef'].workSpaceType = param.workSpaceType;
			this.$refs['workSpaceSidebarContainerRef'].initTaskMenus(param.projectId, param.projectWorkSpaceId, param.workSpaceType, undefined, () => { });
			const url = "#" + this.$route.path + "?projectId=" + param.projectId + "&projectWorkSpaceId=" + param
				.projectWorkSpaceId + "&workSpaceType=" + param.workSpaceType;
			window.location.href = url;
		},
		//顶部标签
		openTaskNavbar(task) {
			this.$refs['workSpaceNavbarRef'].projectId = task.projectId;
			this.$refs['workSpaceNavbarRef'].projectWorkSpaceId = task.projectWorkSpaceId;
			this.$refs['workSpaceNavbarRef'].workSpaceType = task.workSpaceType;
			this.$refs['workSpaceNavbarRef'].taskId = task.taskId;
			this.$refs['workSpaceNavbarRef'].setTaskActiveTab(task.taskId);
			this.$refs['workSpaceNavbarRef'].init();
			this.openTaskContent(task);
		},
		//内容页
		openTaskContent(task) {
			this.$refs['workSpaceMainContainerRef'].projectId = task.projectId;
			this.$refs['workSpaceMainContainerRef'].projectWorkSpaceId = task.projectWorkSpaceId;
			this.$refs['workSpaceMainContainerRef'].workSpaceType = task.workSpaceType;
			this.$refs['workSpaceMainContainerRef'].taskId = task.taskId;
			this.$refs['workSpaceMainContainerRef'].init();

		},
		pageResize() {
			this.$store.commit("global/global/setTableWidth");
		},
		onMouseUp(size) {
			this.$store.state.global.iframeMask = false;
			this.$store.state.global.sideBarWidth = size;
			this.$refs['workSpaceNavbarRef'].transferTabPanleCalculate();
			this.$refs['workSpaceMainContainerRef'].transferIFrameWidthCalculate();
		},
		onMouseDown() {
			this.$store.state.global.iframeMask = true;
		},
		openTaskCompare(taskInfo) {
			this.$refs['eTaskCompareRef'].init(taskInfo);
			this.$refs['eTaskCompareRef'].dialogVisible = true;
		},
		taskInfoRollBack(taskInfo) {
			this.$refs['workSpaceMainContainerRef'].taskInfoRollBack(taskInfo);
		},
		sidebarCallBack(projectWorkSpaceId) {
			this.$refs['workSpaceHeaderContainerRef'].setActiveIndex(projectWorkSpaceId);
		}
	}
}
</script>
<style scoped="scoped"></style>