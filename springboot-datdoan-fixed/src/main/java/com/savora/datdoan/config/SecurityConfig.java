package com.savora.datdoan.config;

import com.savora.datdoan.entity.HangThanhVien;
import com.savora.datdoan.entity.TaiKhoan;
import com.savora.datdoan.security.CustomUserDetails;
import com.savora.datdoan.security.CustomUserDetailsService;
import com.savora.datdoan.service.HangThanhVienService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private HangThanhVienService hangThanhVienService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/admin", "/admin/**", "/nv/**", "/api/**", "/chat/**",
                    "/cart/**",
                    "/orders", "/orders/**"   // POST multipart (khiếu nại upload ảnh)
                )
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/css/**", "/js/**", "/images/**", "/assets/**",
                    "/webjars/**", "/favicon.ico"
                ).permitAll()
                .requestMatchers("/", "/home", "/menu/**", "/mon/**",
                        "/login", "/register", "/error",
                        "/quenmatkhau",
                        "/rating", "/rating/**",
                        "/cart/vouchers").permitAll()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "NHANVIEN")
                .requestMatchers("/admin").hasAnyRole("ADMIN", "NHANVIEN")
                .requestMatchers("/nv/**").hasRole("NHANVIEN")
                .requestMatchers("/nv").hasRole("NHANVIEN")
                .requestMatchers("/profile/**", "/order/**",
                                 "/cart/**", "/checkout/**").hasAnyRole("KHACHHANG", "ADMIN")
                .requestMatchers("/orders", "/orders/**").hasAnyRole("KHACHHANG", "ADMIN", "NHANVIEN") // ← thêm NHANVIEN
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("hoTen")
                .passwordParameter("matKhau")
                .successHandler(loginSuccessHandler())
                .failureHandler(loginFailureHandler())
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) ->
                    res.sendRedirect("/login?required=1"))
                .accessDeniedHandler((req, res, e) ->
                    res.sendRedirect("/access-denied"))
            )
            .sessionManagement(session -> session
                .sessionFixation(fix -> fix.changeSessionId())
                .maximumSessions(3)
            )
            .userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return (HttpServletRequest req, HttpServletResponse res, Authentication auth) -> {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

            if (user.isAdmin()) {
                req.getSession().setAttribute("taikhoan", user.getTaiKhoan());
                res.sendRedirect("/admin?action=dashboard");

            } else if (user.isNhanVien()) {
                req.getSession().setAttribute("nhanvien", user.getNhanVien());
                res.sendRedirect("/nv");

            } else {
                // ROLE_KHACHHANG — set hạng thành viên vào session
                TaiKhoan tk = user.getTaiKhoan();
                HangThanhVien hang = hangThanhVienService.getHangCuaKhach(tk.getTongChiTieu());
                tk.setHangThanhVienObj(hang);
                req.getSession().setAttribute("taikhoan", tk);
                req.getSession().setAttribute("hangThanhVien", hang);
                res.sendRedirect("/home");
            }
        };
    }

    @Bean
    public AuthenticationFailureHandler loginFailureHandler() {
        return (HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) -> {
            String errorParam = (ex instanceof DisabledException) ? "locked" : "invalid";
            res.sendRedirect("/login?error=" + errorParam);
        };
    }
}