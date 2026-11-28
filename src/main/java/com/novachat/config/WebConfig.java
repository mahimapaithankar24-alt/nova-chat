package com.novachat.config;

import com.novachat.security.AppUserDetails;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final RateLimiter rateLimiter;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                // Only count real sends, once: skip reads and the async re-dispatch of a stream.
                if (request.getDispatcherType() != DispatcherType.REQUEST || !"POST".equals(request.getMethod())) {
                    return true;
                }
                var auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.getPrincipal() instanceof AppUserDetails user) {
                    int remaining = rateLimiter.acquire(user.id());
                    response.setHeader("X-RateLimit-Limit", String.valueOf(rateLimiter.limit()));
                    response.setHeader("X-RateLimit-Remaining", String.valueOf(remaining));
                }
                return true;
            }
        }).addPathPatterns("/api/chat/**");
    }

    /** When the built frontend is bundled into the jar, let its client-side routes load index.html. */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : new String[]{"/login", "/register", "/documents", "/c/{id}"}) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }
}
