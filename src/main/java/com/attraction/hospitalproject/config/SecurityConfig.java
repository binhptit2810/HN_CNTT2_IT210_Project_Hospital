package com.attraction.hospitalproject.config;

import com.attraction.hospitalproject.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

/**
 * SecurityConfig - Cấu hình Spring Security cho ứng dụng
 * Tác dụng:
 * 1. Password encoding (mã hóa mật khẩu BCrypt)
 * 2. User Details Service (tải thông tin user từ database)
 * 3. Security Filter Chain (phân quyền truy cập theo role)
 * 4. Login/Logout configuration
 * 5. Authentication failure handler
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    /**
     * Tác dụng: Cung cấp BCryptPasswordEncoder Bean
     * Dùng để mã hóa và kiểm tra mật khẩu
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Tác dụng: Cung cấp UserDetailsService Bean
     * Dùng để tải thông tin user từ database khi Spring Security cần
     * Xử lý:
     * 1. Tìm user từ username
     * 2. Mapping sang Spring Security User object
     * 3. Set các thông tin: password (encrypted), roles, locked status, enabled status
     */
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByUsername(username)
                .map(user -> org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole().name())
                        .accountLocked(user.getLocked())
                        .disabled(!user.getEnabled())
                        .build())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Tài khoản không tồn tại"));
    }

    /**
     * Tác dụng: Cung cấp AuthenticationManager Bean
     * Dùng để xác thực user (authenticate credentials)
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Tác dụng: Định nghĩa Security Filter Chain - phân quyền truy cập
     * Xử lý:
     * 1. Cho phép truy cập công khai: /login, /register, /error, /css/**, /js/**, /images/**
     * 2. Phân quyền theo role:
     *    - /admin/** → yêu cầu ADMIN role
     *    - /doctor/** → yêu cầu DOCTOR role
     *    - /patient/** → yêu cầu PATIENT role
     *    - /dispense/** → yêu cầu ADMIN role
     * 3. /profile/** → yêu cầu authenticated (bất kỳ role nào)
     * 4. Các request khác → yêu cầu authenticated
     *
     * Form Login:
     * - Login page: /login
     * - Processing URL: /perform_login
     * - Success URL: /home
     * - Failure handler: loginFailureHandler()
     *
     * Logout:
     * - Logout URL: /logout
     * - Success URL: /login?logout
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Phân quyền truy cập
                .authorizeHttpRequests(auth -> auth
                        // Cho phép công khai
                        .requestMatchers("/login", "/register", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                        // Phân quyền theo role
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/doctor/**").hasRole("DOCTOR")
                        .requestMatchers("/patient/**").hasRole("PATIENT")
                        .requestMatchers("/dispense/**").hasRole("ADMIN")
                        .requestMatchers("/profile/doctor/**").hasRole("DOCTOR")
                        .requestMatchers("/profile/patient/**").hasRole("PATIENT")
                        .requestMatchers("/profile/**").authenticated()
                        // Các request khác yêu cầu authenticated
                        .anyRequest().authenticated()
                )
                // Cấu hình Form Login
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/perform_login")
                        .defaultSuccessUrl("/home", true)
                        .failureHandler(loginFailureHandler())
                        .permitAll()
                )
                // Cấu hình Logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );
        return http.build();
    }

    /**
     * Tác dụng: Xử lý khi đăng nhập thất bại
     * Xử lý:
     * 1. Kiểm tra username có trống không
     * 2. Kiểm tra password có trống không
     * 3. Nếu cả 2 không trống nhưng sai: lưu exception vào session, redirect sang /login?error
     * 4. Nếu username/password trống: redirect sang /login?usernameEmpty/passwordEmpty
     *
     * Tác dụng lưu exception vào session:
     * - Giúp template login.html có thể truy cập exception thông qua ${session.SPRING_SECURITY_LAST_EXCEPTION}
     * - Để hiển thị thông báo lỗi chi tiết (VD: "Sai tài khoản hoặc mật khẩu")
     */
    @Bean
    public AuthenticationFailureHandler loginFailureHandler() {
        return (request, response, exception) -> {
            // Lấy username + password từ form, trim whitespace
            String username = getTrimmedParam(request, "username");
            String password = getTrimmedParam(request, "password");
            boolean usernameEmpty = username == null || username.isEmpty();
            boolean passwordEmpty = password == null || password.isEmpty();

            StringBuilder redirectUrl = new StringBuilder("/login");
            boolean hasParam = false;

            // Nếu cả 2 không trống nhưng sai: lưu exception
            if (!usernameEmpty && !passwordEmpty) {
                redirectUrl.append("?error");
                hasParam = true;
                // Lưu exception vào session để template có thể truy cập
                HttpSession session = request.getSession();
                session.setAttribute("SPRING_SECURITY_LAST_EXCEPTION", exception);
            }

            // Nếu username trống
            if (usernameEmpty) {
                redirectUrl.append(hasParam ? "&" : "?").append("usernameEmpty");
                hasParam = true;
            }

            // Nếu password trống
            if (passwordEmpty) {
                redirectUrl.append(hasParam ? "&" : "?").append("passwordEmpty");
            }

            // Redirect sang login với các query params
            response.sendRedirect(redirectUrl.toString());
        };
    }

    /**
     * Tác dụng: Helper method - Lấy và trim parameter từ request
     */
    private String getTrimmedParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? null : value.trim();
    }
}
