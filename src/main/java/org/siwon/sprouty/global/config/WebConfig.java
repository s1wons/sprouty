package org.siwon.sprouty.global.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author 박 시 원
 * @version 1.0
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    @Value("${sprouty.api.prefix}")
    private String prefix;

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        /* 모든 RestController에 공통으로 /api/v{version} 접두사 적용 */
        configurer.addPathPrefix(
                prefix,
                HandlerTypePredicate.forAnnotation(RestController.class)
                        .and(HandlerTypePredicate.forBasePackage("org.siwon.sprouty")));
    }
}