package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.LoginRequest;
import com.attraction.hospitalproject.model.RegisterRequest;
import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * AuthController - Xử lý xác thực người dùng
 * Tác dụng: Quản lý đăng ký, đăng nhập và chuyển hướng trang chủ dựa trên vai trò
 */
@Controller
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();


    // Constructor - Khởi tạo dependencies

    @Autowired
    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }


     // Tác dụng: Hiển thị trang đăng ký
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }
     // Tác dụng: Xử lý đăng ký tài khoản mới
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult bindingResult,
                           HttpServletRequest httpServletRequest,
                           HttpServletResponse httpServletResponse) {
        // Kiểm tra validation
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            // Gọi service để tạo tài khoản bệnh nhân mới

            // Role.PATIENT được set cứng vì chỉ bệnh nhân mới được đăng ký qua UI
            userService.register(request.getUsername().trim(), request.getPassword(), Role.PATIENT,
                    request.getFullName(), request.getPhone(), request.getAddress(), null);

//            // Tự động đăng nhập người dùng vừa tạo
//            UsernamePasswordAuthenticationToken token =
//                    new UsernamePasswordAuthenticationToken(
//                            request.getUsername().trim(),
//                            request.getPassword()
//                    );
//
//            Authentication authentication = authenticationManager.authenticate(token);
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            // Lưu SecurityContext vào session
//            securityContextRepository.saveContext(SecurityContextHolder.getContext(), httpServletRequest, httpServletResponse);
//
//            // Chuyển hướng đến trang patient
//           return "redirect:/patient";
        } catch (RuntimeException ex) {
            // Nếu có lỗi (ví dụ: username trùng) thì hiện thông báo lỗi
            bindingResult.reject("register", ex.getMessage());
            return "auth/register";
        }
        // Đăng ký thành công, chuyển sang trang login
        return "redirect:/login";
    }


    // Tác dụng: Hiển thị trang đăng nhập
    @GetMapping("/login")
    public String showLoginPage(Model model) {
        // Chỉ thêm loginRequest nếu chưa có trong Model (để tránh mất dữ liệu khi re-render)
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "auth/login";
    }
    // Tác dụng: Chuyển hướng trang chủ dựa trên vai trò của user đã đăng nhập
    @GetMapping({"/", "/home"})
    public String showHomePage(Authentication authentication) {
        // Nếu user chưa đăng nhập
        if (authentication == null) {
            return "redirect:/login";
        }

        String redirectPath = "/home"; // Mặc định
        // Lấy thông tin user từ authentication
        var userOpt = userService.findByUsername(authentication.getName());
        if (userOpt.isPresent()) {
            // Lấy vai trò của user
            Role role = userOpt.get().getRole();
            // Chuyển hướng dựa vào vai trò
            if (role == Role.ADMIN) {
                redirectPath = "/admin";
            } else if (role == Role.DOCTOR) {
                redirectPath = "/doctor";
            } else {
                // Role.PATIENT
                redirectPath = "/patient";
            }
        }
        return "redirect:" + redirectPath;
    }
}
