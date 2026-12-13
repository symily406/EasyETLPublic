package com.easy.run;

import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.jwt.StpLogicJwtForStateless;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import com.easy.run.cache.CacheManagement;
import com.spring.boot.enums.HttpEnum;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.filter.auth.TokenFilter;
import com.spring.boot.filter.params.ParamsFilter;
import com.spring.boot.tenant.TenantInterceptor;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.spring.boot.auth.model.LoginUser;

import java.util.TimeZone;

@SpringBootApplication
@EnableTransactionManagement
@MapperScan({"com.easy.system.**.mapper",
        "com.easy.system.**.entity",
        "com.easy.etl.**.mapper",
        "com.easy.etl.**.entity"})
@ComponentScan({"com.easy.system.**.controller",
        "com.easy.system.**.service",
        "com.easy.etl.**.controller",
        "com.easy.etl.**.service"
})
public class SystemApplication implements WebMvcConfigurer {

    @Autowired
    private TenantInterceptor tenantInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") 
                .allowedOriginPatterns("*") 
                
                .allowCredentials(true) 
                .allowedMethods(new String[]{"GET", "POST"}) 
                .maxAge(3600); 
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/admin/**").addResourceLocations("classpath:/admin/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        
        registry.addInterceptor(new SaInterceptor(handle -> {
            if (StpUtil.isLogin()) {
                LoginUser loginUser = JsonKit.parseObject(String.valueOf(StpUtil.getExtra(LoginUser.KEY)),
                        LoginUser.class);
                if (!StringUtils.equals(CacheManagement.getLoginCode(), loginUser.getLoginCode())
                        && loginUser.getIsSinglePointLogin() == 1) {
                    throw new SaTokenException(HttpEnum.OFFLINE.getCode(), HttpEnum.OFFLINE.getMsg());
                }
            }
        })).addPathPatterns("/**");
        registry.addInterceptor(tenantInterceptor)
                .addPathPatterns("/**")  
                .excludePathPatterns(    
                        "/captcha/*",
                        "/admin/system/login"
                );
    }

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication application = new SpringApplication(SystemApplication.class);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);

    }
}

