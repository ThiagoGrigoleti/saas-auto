package com.vehicledealer.financial.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull; // Added import for @NonNull

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TenantInterceptor tenantInterceptor;
    private final UserInterceptor userInterceptor;

    @Autowired
    public WebConfig(TenantInterceptor tenantInterceptor, UserInterceptor userInterceptor) {
        this.tenantInterceptor = tenantInterceptor;
        this.userInterceptor = userInterceptor;
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(tenantInterceptor);
        registry.addInterceptor(userInterceptor);
    }
}
