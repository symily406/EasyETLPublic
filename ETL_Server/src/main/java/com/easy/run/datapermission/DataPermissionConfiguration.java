package com.easy.run.datapermission;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.spring.boot.permissions.db.rule.IDataPermissionRuleCustomizer;

@Configuration(proxyBeanMethods = false)
public class DataPermissionConfiguration {
	@Bean
	public IDataPermissionRuleCustomizer dataPermissionRuleCustomizer() {
		return rule -> {

		};
	}
}

