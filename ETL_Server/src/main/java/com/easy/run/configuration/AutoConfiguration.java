package com.easy.run.configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.easy.etl.common.expression.date.DateCalculation;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.AviatorEvaluatorInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.core.injector.ISqlInjector;
import com.baomidou.mybatisplus.extension.MybatisMapWrapperFactory;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.spring.boot.auth.IAuth;
import com.spring.boot.ext.plugin.mybatis.IdGenerator.IdGenerator;
import com.spring.boot.ext.plugin.mybatis.injector.delete.DeleteAbsoluteInjector;
import com.spring.boot.filter.auth.TokenFilter;
import com.spring.boot.filter.params.ParamsFilter;
import com.spring.boot.permissions.db.DataPermissionRuleHandler;
import com.spring.boot.permissions.db.rule.IDataPermissionRule;
import com.spring.boot.tenant.TenantHandler;
import com.spring.boot.tenant.table.IgnoreTables;

import cn.dev33.satoken.jwt.StpLogicJwtForStateless;
import cn.dev33.satoken.stp.StpLogic;
import org.springframework.context.annotation.Primary;

@Configuration
public class AutoConfiguration {
	@Value("${mybatis-plus.tenant.enable:true}")
	private Boolean enable;
	@Value("${mybatis-plus.tenant.column:}")
	private String column;

	private final IDataPermissionRule dataPermissionRule;
	private final IgnoreTables ignoreTables;

	public AutoConfiguration(IDataPermissionRule dataPermissionRule, IgnoreTables ignoreTables) {
		this.dataPermissionRule = dataPermissionRule;
		this.ignoreTables = ignoreTables;
	}

	@Bean
	public FilterRegistrationBean tokenFilterRegistration() {
		FilterRegistrationBean registration = new FilterRegistrationBean();
		registration.setFilter(new TokenFilter());
		registration.setOrder(1);
		registration.addUrlPatterns("/*");
		return registration;
	}

	@Bean
	public FilterRegistrationBean filterRegistration() {
		FilterRegistrationBean registration = new FilterRegistrationBean();
		registration.setFilter(new ParamsFilter());
		registration.setOrder(2);
		registration.addUrlPatterns("/*");
		return registration;
	}

	@Bean
	public StpLogic getStpLogicJwt() {
		return new StpLogicJwtForStateless();
	}

	@Bean
	public IdentifierGenerator idGenerator() {
		return new IdGenerator();
	}

	@Bean
	public ConfigurationCustomizer mybatisConfigurationCustomizer() {
		return new ConfigurationCustomizer() {
			@Override
			public void customize(MybatisConfiguration configuration) {
				configuration.setObjectWrapperFactory(new MybatisMapWrapperFactory());
			}
		};
	}

	@Bean
	public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
		return builder -> builder.serializerByType(LocalDateTime.class,
				new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
	}

	@Bean
	public MybatisPlusInterceptor mybatisPlusInterceptor() {
		MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
		
		TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
		tenantInterceptor.setTenantLineHandler(new TenantHandler(ignoreTables, enable, column));
		interceptor.addInnerInterceptor(tenantInterceptor);
		
		interceptor
				.addInnerInterceptor(new DataPermissionInterceptor(new DataPermissionRuleHandler(dataPermissionRule)));
		
		PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor();
		paginationInnerInterceptor.setOptimizeJoin(true);
		paginationInnerInterceptor.setDbType(DbType.POSTGRE_SQL);
		paginationInnerInterceptor.setOverflow(true);
		interceptor.addInnerInterceptor(paginationInnerInterceptor);
		OptimisticLockerInnerInterceptor optimisticLockerInnerInterceptor = new OptimisticLockerInnerInterceptor();
		interceptor.addInnerInterceptor(optimisticLockerInnerInterceptor);
		
		interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
		return interceptor;
	}

	@Primary
	@Bean
	public ISqlInjector sqlInjector() {
		return new DeleteAbsoluteInjector();
	}

}

