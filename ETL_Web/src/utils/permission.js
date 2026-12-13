import store from "@/store/index.js";

/**
 * 检查当前用户是否拥有指定权限
 * @param {string} permission - 权限标识，多个用逗号分隔
 * @returns {boolean}
 */
function checkPermission(permission) {
	if (!permission) return false;
	const roles = store.state.global.roles || [];
	const required = permission.split(",").map(s => s.trim()).filter(Boolean);
	return roles.some(p => required.includes(p));
}

/**
 * v-hasPermi 指令（仿芋道 ruoyi-vue-pro 风格）
 *
 * 使用示例：
 *   <!-- 单个权限 -->
 *   <el-button v-has-permi="'admin:system:user:add'">新增</el-button>
 *
 *   <!-- 多个权限，任一满足即可 -->
 *   <el-button v-has-permi="['perm1', 'perm2']">按钮</el-button>
 *
 *   <!-- 多个权限（逗号分隔的字符串形式） -->
 *   <el-button v-has-permi="'perm1,perm2'">按钮</el-button>
 *
 * 无权限时元素会被直接移除 DOM（与 v-if 行为一致）
 */
const hasPermi = {
	bind(el, binding) {
		const { value } = binding;
		if (!value) return;

		// 统一转为数组：支持字符串 / 数组 / 逗号分隔
		const perms = Array.isArray(value)
			? value.map(String).map(s => s.trim())
			: String(value).split(",").map(s => s.trim()).filter(Boolean);

		if (perms.length === 0) return;

		const roles = store.state.global.roles || [];
		const hasPermission = roles.some(p => perms.includes(p));

		if (!hasPermission && el.parentNode) {
			el.parentNode.removeChild(el);
		}
	},
};

export default {
	checkPermission,
	hasPermi,
};
