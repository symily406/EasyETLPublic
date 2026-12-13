import Vue from "vue";
import VueRouter from "vue-router";
import store from "@/store/index.js";
import {
	setHeaderMenus,
	setMenus,
	setMenuData,
	getMenuData,
	getPermissions,
	setPermissions,
	setFileAccept,
	getRoutePath,
	getIsExternal,
	getUrl,
	geTabs,
	setTabs,
	clearAll
} from "@/utils/localStore.js";

Vue.use(VueRouter);

/** 白名单路径（无需登录即可访问） */
const WHITE_LIST = ['/login', '/auth-redirect'];

// ==================== 路由名称常量 ====================
const ROUTE_NAME = {
	LOGIN: 'login',
	INDEX: 'index',
	DASHBOARD: 'dashboard',
	OPERATION: 'operation',
	OPERATION_DASHBOARD: 'operationDashboard',
};

// ==================== 路由路径常量 ====================
const ROUTE_PATH = {
	LOGIN: '/',
	INDEX: '/index',
	OPERATION: '/operation',
};

// ==================== Meta 工厂函数 ====================
/**
 * 创建路由 meta 对象
 * @param {Object} options
 * @returns {Object}
 */
const createMeta = (options = {}) => ({
	id: "0",
	pid: "",
	menuName: "首页",
	title: "",
	routePath: "",
	isClose: false,
	url: "",
	isExternal: false,
	...options,
});

// ==================== 组件加载函数 ====================
/**
 * 根据 routePath 动态加载组件
 * 支持外部 iframe、内部动态路径、默认 dashboard 三种情况
 *
 * routePath 支持两种格式：
 *   1. 目录路径（如 "/system/user"）→ 自动拼 index.vue
 *   2. 完整文件路径（如 "/system/user/list.vue" 或 "/system/user/index.vue"）→ 直接使用
 */
const loadExternalComponent = () => import('@/views/system/index/modules/iframe/index.vue');
const loadDashboardComponent = () => import('@/views/system/dashboard/index.vue');
const loadViewComponent = (routePath) => {
	// 去掉尾部斜杠，避免出现 // 或 path/index.vue 的组合问题
	const normalized = routePath.replace(/\/+$/, '');
	// 已以 .vue 结尾 → 视为完整文件路径，直接使用；否则拼 /index.vue
	const fullPath = normalized.endsWith('.vue') ? normalized : `${normalized}/index.vue`;
	return () => import(`@/views${fullPath}`);
};

// ==================== 静态路由配置 ====================
const createLoginRoutes = () => [
	{ path: "/login", redirect: "/" },
	{ path: "/", name: ROUTE_NAME.LOGIN, component: () => import("@/views/system/login/index.vue") },
];

const createIndexChildren = () => [
	{
		path: "/",
		name: ROUTE_NAME.DASHBOARD,
		component: loadDashboardComponent,
		meta: createMeta({ routePath: ROUTE_PATH.INDEX }),
	},
	{
		path: ROUTE_PATH.OPERATION,
		name: ROUTE_NAME.OPERATION,
		component: () => import("@/views/system/operation/index/index.vue"),
		children: [
			{
				path: "/",
				name: ROUTE_NAME.OPERATION_DASHBOARD,
				component: () => import("@/views/system/operation/dashboard/index.vue"),
				meta: createMeta({ routePath: "/dashboardIndex" }),
			},
		],
	},
];

const createIndexRoute = () => ({
	path: ROUTE_PATH.INDEX,
	name: ROUTE_NAME.INDEX,
	component: () => import("@/views/system/index/index.vue"),
	children: createIndexChildren(),
});

/** 工作空间路由（数据集成） */
const workSpaceDataIntegrationRoute = {
	path: "/workSpace/dataIntegration",
	name: "workSpaceDataIntegration",
	component: () => import("@/views/workSpace/dataIntegration/index/index.vue"),
	children: [
		{
			path: "/",
			name: "dataIntegrationDashboard",
			component: () => import("@/views/workSpace/dataIntegration/dashboard/index.vue"),
			children: [],
			meta: createMeta({
				id: "1000",
				menuName: "数据集成",
				routePath: "/dataIntegrationDashboard",
				isClose: true,
				isTask: true,
			}),
		},
	],
};

/** 工作空间路由（任务） */
const workSpaceIndexRoute = {
	path: "/workSpace/index",
	name: "workSpaceIndex",
	desc: "工作空间路由",
	component: () => import("@/views/workSpace/index/index.vue"),
	children: [
		{
			path: "/",
			name: "workSpaceTask",
			desc: "工作空首页",
			component: () => import("@/views/workSpace/task/index/index.vue"),
			meta: createMeta({
				id: "1000",
				menuName: "数据集成",
				routePath: "/workSpaceTask",
				isClose: true,
				isTask: true,
			}),
		},
	],
};

/** 工作空间面板路由 */
const workSpaceDashboardRoute = {
	path: "/workSpace/index/dashboard",
	name: "workSpaceSaskDashboard",
	component: () => import("@/views/workSpace/task/dashboard/index.vue"),
	desc: "工作空间面板",
};

/** 任务类型路由 */
const taskRoutes = [
	{ path: "/workSpace/task/dataxTask", name: "dataxTask", component: () => import("@/views/admin/etl/projectTask/dataxTask.vue"), desc: "datax同步任务" },
	{ path: "/workSpace/task/sqlTask", name: "sqlTask", component: () => import("@/views/admin/etl/projectTask/sqlTask.vue"), desc: "sql脚本任务" },
	{ path: "/workSpace/task/flinkTask", name: "flinkTask", component: () => import("@/views/admin/etl/projectTask/flinkTask.vue"), desc: "flink任务" },
	{ path: "/workSpace/task/flowTask", name: "flowTask", component: () => import("@/views/admin/etl/projectTask/flowTask.vue"), desc: "工作流" },
];

/** 合并所有静态路由（登录路由 + 主框架路由 + 工作空间路由 + 任务路由） */
let constantRoutes = [
	...createLoginRoutes(),
	createIndexRoute(),
	workSpaceDataIntegrationRoute,
	workSpaceIndexRoute,
	workSpaceDashboardRoute,
	...taskRoutes,
];

// ==================== 路由实例管理 ====================
const createRouter = () => new VueRouter({
	// mode: 'history', // require service support
	scrollBehavior: () => ({ y: 0 }),
	routes: constantRoutes,
});

let router = createRouter();

/** 重置路由（退出登录时调用） */
export function resetRouter() {
	const newRouter = createRouter();
	router.matcher = newRouter.matcher;
}

// ==================== 路由守卫 ====================
router.beforeEach((to, from, next) => {
	// 1. 根路径 → 清空缓存后放行（登录页组件本身就是 /）
	if (to.path === '/') {
		clearAllStore();
		next();
		return;
	}

	// 2. /login → 清空缓存后跳转 /（登录页）
	if (to.path === '/login') {
		clearAllStore();
		next({ path: '/' });
		return;
	}

	// 2. 白名单路径直接放行
	if (WHITE_LIST.includes(to.path)) {
		next();
		return;
	}

	// 3. 已登录（有角色）直接放行
	const hasRoles = store.state.global.roles && store.state.global.roles.length > 0;
	if (hasRoles) {
		next();
		return;
	}
	
	if(taskRoutes.findIndex(item=>item.path==to.path)>-1){
		next();
		return;
	}

	// 4. 未登录 → 初始化菜单和路由
	const { isExternal, url } = initIndexPage();
	store.dispatch("system/menu/initMenu", {}).then(res => {
		setFileAccept(res.data.fileAccept);

		// 生成菜单树
		store.state.global.headerMenus = []; // 先清空，避免递归时重复叠加
		const asyMenu = initMenu(res.data.menus);
		store.state.global.menus = asyMenu;

		// 动态添加路由（挂到 operation 路由下）
		const asyRoutes = addDynamicRoutes(res.data.menus);
		const operationChildren = findOperationRouteChildren();
		operationChildren.push(...asyRoutes);

		resetRouter();
		addIndexTab();
		initRole(res.data.permissions);

		// 处理外部链接跳转
		if (parseInt(isExternal) === 1) {
			next({ ...to, replace: false, query: { url: encodeURIComponent(url) } });
		} else {
			next({ ...to, replace: false });
		}
	}).catch(error => {
		clearAllStore();
		console.error(error);
		next({ path: '/login' });
	});
});

// ==================== 辅助函数 ====================

/**
 * 根据路由名称查找 operation 路由的 children 数组引用
 * 替代原 constantRoutes[2].children[1].children 的硬编码索引
 * @returns {Array}
 */
function findOperationRouteChildren() {
	const indexRoute = constantRoutes.find(r => r.name === ROUTE_NAME.INDEX);
	if (!indexRoute || !indexRoute.children) return [];
	const operationRoute = indexRoute.children.find(r => r.name === ROUTE_NAME.OPERATION);
	return operationRoute ? operationRoute.children : [];
}

/**
 * 初始化管理员首页
 * 根据本地存储中的配置，动态修改 dashboard 组件指向
 * @returns {{isExternal: string|number, url: string}}
 */
function initIndexPage() {
	const routePath = getRoutePath();
	const isExternal = getIsExternal();
	const url = getUrl();

	// 找到 dashboard 路由并替换其 component
	const indexRoute = constantRoutes.find(r => r.name === ROUTE_NAME.INDEX);
	if (!indexRoute || !indexRoute.children) return { isExternal, url };

	const dashboardRoute = indexRoute.children.find(r => r.name === ROUTE_NAME.DASHBOARD);
	if (!dashboardRoute) return { isExternal, url };

	if (routePath) {
		if (parseInt(isExternal) === 1) {
			dashboardRoute.component = loadExternalComponent;
			dashboardRoute.meta = createMeta({
				routePath: ROUTE_PATH.INDEX,
				url,
				isExternal: true,
			});
		} else {
			dashboardRoute.component = loadViewComponent(routePath);
			dashboardRoute.meta = createMeta({ routePath: ROUTE_PATH.INDEX });
		}
	} else {
		dashboardRoute.component = loadDashboardComponent;
		dashboardRoute.meta = createMeta({ routePath: ROUTE_PATH.INDEX });
	}

	return { isExternal, url };
}

/**
 * 添加首页 tab（恢复已保存的 tab 状态）
 */
function addIndexTab() {
	let tabs = store.state.global.tabs;
	const storeTabs = geTabs();
	if (tabs.length === 0 && storeTabs) {
		tabs = JSON.parse(storeTabs);
		store.commit("global/global/updateTabs", tabs);
	}

	const mainTabs = [];
	const indexRoute = constantRoutes.find(r => r.name === ROUTE_NAME.INDEX);
	let dashboardMeta = null;
	if (indexRoute && indexRoute.children) {
		const found = indexRoute.children.find(r => r.name === ROUTE_NAME.DASHBOARD);
		if (found) dashboardMeta = found.meta;
	}
	if (dashboardMeta) {
		mainTabs.push(dashboardMeta);
		tabs.forEach(item => {
			if (item.id !== dashboardMeta.id) {
				mainTabs.push(item);
			}
		});
	}
	setTabs(JSON.stringify(mainTabs));
	store.commit("global/global/updateTabs", mainTabs);
}

/**
 * 递归初始化菜单树（过滤隐藏菜单）
 * @param {Array} menuList
 * @returns {Array}
 */
function initMenu(menuList = []) {
	const menus = [];
	menuList.forEach(item => {
		if (!item.isHidden) {
			if (item.isMenu) {
				menus.push({
					id: item.id,
					pid: item.pid,
					menuName: item.menuName,
					title: item.title,
					icon: item.icon,
					routePath: item.routePath,
					isClose: item.isClose,
					url: item.url,
					isExternal: item.isExternal,
				});
				store.state.global.searchRouter.push({
					id: item.id,
					pid: item.pid,
					menuName: item.menuName,
					title: item.title,
					routePath: item.routePath,
					isClose: item.isClose,
					url: item.url,
					isExternal: item.isExternal,
				});
			} else {
				menus.push({
					id: item.id,
					pid: item.pid,
					menuName: item.menuName,
					title: item.title,
					icon: item.icon,
					children: initMenu(item.children),
				});
			}
		}

		// 添加所有菜单到扁平列表
		initAllMenus({
			id: item.id,
			pid: item.pid,
			menuName: item.menuName,
			title: item.title,
			icon: item.icon,
			routePath: item.routePath,
			isClose: item.isClose,
			url: item.url,
			isExternal: item.isExternal,
		});
		initHeaderMenu(item);
	});

	setHeaderMenus(store.state.global.headerMenus);
	setMenus(menus);
	return menus;
}

/** 收集顶级菜单作为头部菜单 */
function initHeaderMenu(menu) {
	if (Number(menu.pid) === 0) {
		store.state.global.headerMenus.push(menu);
	}
}

/** 添加角色权限到 store */
function initRole(roles) {
	roles.forEach(role => {
		if (store.state.global.roles.indexOf(role) === -1) {
			store.state.global.roles.push(role);
		}
	});
}

/** 添加所有菜单到全局扁平列表（去重） */
function initAllMenus(menu) {
	const exists = store.state.global.allMenus.some(item => item.id === menu.id);
	if (!exists) {
		store.state.global.allMenus.push(menu);
	}
}

/**
 * 递归生成动态路由配置
 * @param {Array} menuList
 * @returns {Array}
 */
function addDynamicRoutes(menuList = []) {
	const routes = [];
	menuList.forEach(item => {
		if (item.isMenu) {
			routes.push(item.isExternal
				? {
					path: item.routePath,
					name: item.pageName,
					component: loadExternalComponent,
					meta: createMeta({
						id: item.id,
						pid: item.pid,
						menuName: item.menuName,
						title: item.title,
						routePath: item.routePath,
						isClose: item.isClose,
						url: item.url,
						isExternal: item.isExternal,
					}),
				}
				: {
					path: item.routePath,
					name: item.pageName,
					component: loadViewComponent(item.routePath),
					meta: createMeta({
						id: item.id,
						pid: item.pid,
						menuName: item.menuName,
						title: item.title,
						routePath: item.routePath,
						isClose: item.isClose,
						url: item.url,
						isExternal: item.isExternal,
					}),
				}
			);
		}
		if (item.children && item.children.length > 0) {
			const children = addDynamicRoutes(item.children);
			routes.push(...children);
		}
	});
	return routes;
}

/** 清空所有 store 状态和本地缓存 */
function clearAllStore() {
	clearAll();
	store.state.global.menus = [];
	store.state.global.tabs = [];
	store.state.global.roles = [];
	store.state.global.allMenus = [];
	store.state.global.headerMenus = [];
	store.state.global.navs = [];
	store.state.global.searchRouter = [];
	store.state.global.tabIndex = '0';
	store.state.global.uploadNum = 0;
	store.state.global.uploadFileIndex = 0;
}

export default router;
