package com.minibank.api.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web settings: which paths need an access token.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Checks the access tokens. */
    private final AuthInterceptor authInterceptor;

    /**
     * Creates the settings.
     *
     * @param authInterceptor the interceptor that checks the access tokens
     */
    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /**
     * Requires a token for the whole API except the sign-in (REQ-003). The health endpoints of the actuator are
     * outside of {@code /api} and stay open.
     *
     * @param registry the registry of interceptors
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login");
    }
}
