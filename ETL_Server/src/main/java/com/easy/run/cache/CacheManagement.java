package com.easy.run.cache;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.db.Entity;
import com.easy.etl.cache.CacheCore;
import com.easy.etl.core.constant.GlobalCache;
import com.easy.etl.core.init.Config;
import com.easy.etl.conf.entity.Conf;
import com.easy.etl.conf.vo.ConfVo;
import com.easy.system.file.dto.FileConfigDTO;
import com.easy.system.file.service.IFileConfigService;
import com.easy.system.file.service.impl.FileConfigServiceImpl;
import com.easy.system.menu.service.IMenuService;
import com.easy.system.menu.vo.StaffMenuVo;
import com.spring.boot.auth.IAuth;
import com.spring.boot.auth.model.LoginUser;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.cache.CacheKit;
import com.spring.boot.ext.plugin.context.Application;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 缓存管理
 *
 * @author plink002
 */
public class CacheManagement {
	@Resource
	private IMenuService menuService;

	@Resource
	private IAuth auth;
	@Resource
	private IFileConfigService fileConfigService;

	public static void setCaptchaCache(String key, String value) {
		CacheKit.put(GlobalCache.captchaCacheName, GlobalCache.captchaCachePrefix.concat("_").concat(key), value.toUpperCase());
	}

	public static String getCaptcha(String key) {
		String captchaValue = CacheKit.get(GlobalCache.captchaCacheName, GlobalCache.captchaCachePrefix.concat("_").concat(key), String.class);
		CacheKit.get(GlobalCache.captchaCacheName, GlobalCache.captchaCachePrefix.concat("_").concat(key));
		return captchaValue;
	}

	public static void setStaffMenuCache(String staffId, List<StaffMenuVo> list) {
		String key = GlobalCache.staffMenuCachePrefix.concat("_").concat(staffId);
		CacheKit.put(GlobalCache.staffMenuCacheName, key, list);
	}

	public static void clearStaffMenuCache() {
		CacheKit.removeAll(GlobalCache.staffMenuCacheName);
	}

	public static List<StaffMenuVo> getStaffMenuCache(String staffId) {
		String key = GlobalCache.staffMenuCachePrefix.concat("_").concat(staffId);
		return CacheKit.get(GlobalCache.staffMenuCacheName, key, List.class);
	}

	public static void setStaffRoleCode(String staffId, Object value) {
		String key = GlobalCache.staffRoleCodeCachePrefix.concat("_").concat(staffId);
		CacheKit.put(GlobalCache.staffRoleCodeCacheName, key, value);
	}

	public static List<String> getStaffRoleCode(String staffId) {
		String key = GlobalCache.staffRoleCodeCachePrefix.concat("_").concat(staffId);
		return CacheKit.get(GlobalCache.staffRoleCodeCacheName, key, List.class);
	}

	public static void clearStaffRoleCode() {
		CacheKit.removeAll(GlobalCache.staffRoleCodeCacheName);
	}

	public static void setStaffPermissions(String staffId, List<String> roles) {
		String key = GlobalCache.staffRoleCachePrefix.concat("_").concat(staffId);
		CacheKit.put(GlobalCache.staffRoleCacheName, key, roles);
	}

	public static List<String> getStaffPermissions(String staffId) {
		String key = GlobalCache.staffRoleCachePrefix.concat("_").concat(staffId);
		return CacheKit.get(GlobalCache.staffRoleCacheName, key, List.class);
	}

	public static void clearStaffPermissions() {
		CacheKit.removeAll(GlobalCache.staffRoleCacheName);
	}

	public static void setStaffFileConfig(String companyId, Object fileAccept) {
		String key = GlobalCache.staffFileConfigCachePrefix.concat("_").concat(companyId);
		CacheKit.put(GlobalCache.staffFileConfigCacheName, key, fileAccept);
	}

	public static String getStaffFileConfig(String companyId) {
		String key = GlobalCache.staffFileConfigCachePrefix.concat("_").concat(companyId);
		return CacheKit.get(GlobalCache.staffFileConfigCacheName, key, String.class);
	}

	public static void clearStaffFileConfig() {
		CacheKit.removeAll(GlobalCache.staffFileConfigCacheName);
	}

	public static void clearMenuRolePermissions() {
		LoginUser loginUser=JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),LoginUser.class);
		String staffId = loginUser.getStaffId();
		String companyId = loginUser.getCompanyId();

		CacheKit.remove(GlobalCache.staffRoleCacheName, GlobalCache.staffRoleCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffRoleCodeCacheName, GlobalCache.staffRoleCodeCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffMenuCacheName, GlobalCache.staffMenuCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffFileConfigCacheName, GlobalCache.staffFileConfigCachePrefix.concat("_").concat(companyId));

		IAuth auth = (IAuth) Application.getBean("auth");
		
		auth.queryStaffPermissions(staffId, null);
		
		auth.queryStaffRoleCode(staffId, null);
		
		FileConfigDTO dto = new FileConfigDTO();
		dto.setCompanyId(companyId);
		IFileConfigService fileConfigService = Application.getBean(FileConfigServiceImpl.class);
		fileConfigService.queryFileAccept(dto);
	}

	public static void clearStaffCache() {
		LoginUser loginUser=JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),LoginUser.class);
		String staffId = loginUser.getStaffId();
		String companyId = loginUser.getCompanyId();
		CacheKit.remove(GlobalCache.staffRoleCacheName, GlobalCache.staffRoleCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffRoleCodeCacheName, GlobalCache.staffRoleCodeCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffMenuCacheName, GlobalCache.staffMenuCachePrefix.concat("_").concat(staffId));
		CacheKit.remove(GlobalCache.staffFileConfigCacheName, GlobalCache.staffFileConfigCachePrefix.concat("_").concat(companyId));
		CacheKit.remove(GlobalCache.loginCodeCacheName, GlobalCache.loginCodeCachePrefix.concat("_").concat(staffId));
	}

	public static void setLoginCode() {
		LoginUser loginUser=JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),LoginUser.class);
		String staffId = loginUser.getStaffId();
		String loginCode = loginUser.getLoginCode();
		CacheKit.put(GlobalCache.loginCodeCacheName, GlobalCache.loginCodeCachePrefix.concat("_").concat(staffId), loginCode);
	}

	public static String getLoginCode() {
		LoginUser loginUser=JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),LoginUser.class);
		String staffId = loginUser.getStaffId();
		return CacheKit.get(GlobalCache.loginCodeCacheName, GlobalCache.loginCodeCachePrefix.concat("_").concat(staffId), String.class);
	}

	public static void clearLoginCode() {
		LoginUser loginUser=JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),LoginUser.class);
		String staffId = loginUser.getStaffId();
		String loginCode = loginUser.getLoginCode();
		CacheKit.remove(GlobalCache.loginCodeCacheName, GlobalCache.loginCodeCachePrefix.concat("_").concat(staffId));
	}

	public static void setSqlResult(String jobId, String result) {
		String key = CacheCore.getSqlResultKey(jobId);
		String name = String.format("%s#%d", GlobalCache.sqlResultCacheName, GlobalCache.sqlResultExpirationTime);
		CacheKit.put(name, key, result);
	}

	public static String getSqlResult(String jobId) {
		String key = CacheCore.getSqlResultKey(jobId);
		String name = String.format("%s#%d", GlobalCache.sqlResultCacheName, GlobalCache.sqlResultExpirationTime);
		String result = CacheKit.get(name, key, String.class);
		return result;
	}

	public static void setDbColumns(String dbSourceId, String scheam, String tableName, String result) {
		String key = String.format("%s_%s_%s_%s", GlobalCache.dbTableColumnCachePrefix, dbSourceId, scheam, tableName);
		CacheKit.put(GlobalCache.dbTableColumnCacheName, key, result);
	}

	public static String getDbColumns(String dbSourceId, String scheam, String tableName) {
		String key = String.format("%s_%s_%s_%s", GlobalCache.dbTableColumnCachePrefix, dbSourceId, scheam, tableName);
		String result = CacheKit.get(GlobalCache.dbTableColumnCacheName, key, String.class);
		return result;
	}

	public static void removeSqlResultById(String jobId) {
		String key = GlobalCache.sqlResultCachePrefix.concat("_").concat(jobId).concat("_").concat(DateFormatUtils.format(new Date(), "yyyyMMdd"));
		CacheKit.remove(GlobalCache.sqlResultCacheName, key);
	}

	public static void clearAllSqlResult() {
		CacheKit.removeAll(GlobalCache.sqlResultCacheName);
	}

	public static void setConf(ConfVo conf) {
		CacheKit.put(GlobalCache.confCacheName, GlobalCache.confCachePrefix, JsonKit.toJsonString(conf));
	}

	public static ConfVo getConf() {
		String conf = CacheKit.get(GlobalCache.confCacheName, GlobalCache.confCachePrefix, String.class);
		if (StringUtils.isEmpty(conf)) {
			return null;
		}
		return JsonKit.parseObject(conf, ConfVo.class);
	}

	public static void clearConf() {
		CacheKit.removeAll(GlobalCache.confCacheName);
	}

	public static void setTaskStopCache(String jobId) {
		String key = CacheCore.getTaskStopKey(jobId);
		String name = CacheCore.getTaskStopName();
		CacheKit.put(name, key, jobId);
	}

	public static void getTaskStopCache(String jobId) {
		String key = CacheCore.getTaskStopKey(jobId);
		String name = CacheCore.getTaskStopName();
		CacheKit.put(name, key, jobId);
	}
}

