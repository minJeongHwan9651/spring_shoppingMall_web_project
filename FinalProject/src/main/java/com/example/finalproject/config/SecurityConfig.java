package com.example.finalproject.config;

import com.example.finalproject.security.ApiKeyFilter;
import com.example.finalproject.security.CustomSocialLoginSuccessHandler;
import com.example.finalproject.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.IpAddressMatcher;

@Configuration
@EnableWebSecurity // 스프링 시큐리티 설정을 활성화합니다.
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final CustomSocialLoginSuccessHandler customSocialLoginSuccessHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        final IpAddressMatcher LOCAL_IPV4 = new IpAddressMatcher("127.0.0.1");
        final IpAddressMatcher LOCAL_IPV6 = new IpAddressMatcher("0:0:0:0:0:0:0:1");
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter("springfinalprojectshoppingwebkey");

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/**").access((authentication, context) -> {
                                    var request = context.getRequest();
                                    boolean isLocal = LOCAL_IPV4.matches(request) || LOCAL_IPV6.matches(request);
                                    return new AuthorizationDecision(isLocal);
                                })
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/assets/**").permitAll() // 정적 리소스 허용
                        .requestMatchers("/", "/member/login", "/member/register","/member/reset_password", "/shop/**").permitAll() // 누구나 접근 가능
                        .anyRequest().authenticated() // 그 외(마이페이지 등)는 로그인 필요
                )
                // [ ✨ 핵심: 로그인 설정 ]
                .formLogin(form -> form
                        .loginPage("/member/login")       // 1. 로그인 페이지 URL (GET)
                        .loginProcessingUrl("/member/login") // 2. HTML Form의 action URL (POST)
                        .usernameParameter("email")       // 3. 로그인 ID로 사용할 HTML input의 name
                        .defaultSuccessUrl("/")           // 4. 로그인 성공 시 이동할 페이지
                        .failureUrl("/member/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/") // 로그아웃 성공 시 이동할 페이지
                        .invalidateHttpSession(true) // 세션 날리기
                )
                .csrf(AbstractHttpConfigurer::disable)

                .addFilterBefore(apiKeyFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)

                .oauth2Login(oauth -> oauth
                .loginPage("/member/login") // 로그인 페이지 같이 씀
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .successHandler(customSocialLoginSuccessHandler)
                );
        return http.build();
    }
}