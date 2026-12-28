package org.siwon.sprouty.global.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * @author 박 시 원
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] ALLOWED_REQUEST_URLS = {
            "/",
            "/sign-up",
            "/api/v1/auth/**",
            "/api/v1/users/is-duplicated-email",
            "/api/v1/users/is-duplicated-nickname",
            "/api/v1/users"
    };

    /**
     * HTTP 요청에 대한 인증 및 인가 등의 보안 처리를 담당하는 필터들을 구성한 {@link SecurityFilterChain}을 스프링 빈으로 등록한다.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        /* HTTP 기본 인증 비활성화 */
        http.httpBasic(AbstractHttpConfigurer::disable);
        /* 폼 로그인 비활성화 */
        http.formLogin(AbstractHttpConfigurer::disable);
        /* CSRF 보호 비활성화 */
        http.csrf(AbstractHttpConfigurer::disable);

        /* H2 콘솔 사용을 위한 X-Frame-Options 헤더 : 동일 도메인 내 프레임 렌더링 허용 */
        http.headers(header -> header
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));

        /* 특정 HTTP 요청에 대한 인가 정책 설정 */
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .requestMatchers(PathRequest.toH2Console()).permitAll()
                .requestMatchers(ALLOWED_REQUEST_URLS).permitAll()
                .anyRequest().authenticated());

        /* 세션 관리 정책 설정 */
        http.sessionManagement(session -> session
                // 사용자 당 최대 허용 세션 수 제한
                .maximumSessions(1)
                // false : 신규 로그인 시 기존 세션 만료, true : 동시 로그인 차단
                .maxSessionsPreventsLogin(false)
                // 세션 만료시 이동할 URL
                .expiredUrl("/"));

        return http.build();
    }

    /**
     * 서블릿 컨테이너에서 발생하는 세션 이벤트(생성-변경-삭제)를 스프링 시큐리티 이벤트로 변환 후 전달해주는
     * {@link HttpSessionEventPublisher}을 스프링 빈으로 등록한다.
     */
    @Bean
    public HttpSessionEventPublisher sessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * 비밀번호 암호화 객체를 스프링 빈으로 등록한다.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}