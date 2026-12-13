package com.easy.etl.run.datapermission;

import com.spring.boot.permissions.db.rule.IDataPermissionRuleCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class DataPermissionConfiguration {
	@Bean
	public IDataPermissionRuleCustomizer dataPermissionRuleCustomizer() {
		return rule -> {

		};
	}
}
