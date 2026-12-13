package com.easy.etl.run.tenant;

import com.spring.boot.tenant.table.IgnoreTablesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration(proxyBeanMethods = false)
public class IgnoreTablesConfiguration {
	@Bean
	public IgnoreTablesCustomizer ignoreTablesCustomizer() {
		return rule -> {

		};
	}
}
