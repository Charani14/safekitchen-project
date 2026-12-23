package com.safekitchen.controller;

import com.safekitchen.dto.RegisterForm;
import com.safekitchen.security.JwtAuthFilter;
import com.safekitchen.security.JwtUtil;
import com.safekitchen.model.ApprovalStatus;
import com.safekitchen.model.Role;
import com.safekitchen.model.User;
import com.safekitchen.service.BusinessException;
import com.safekitchen.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletResponse response) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (AuthenticationException e) {
            return "redirect:/login?error";
        }
        User user = userService.findByEmail(email); //user role and hotel niklega isse
        String blocked = loginBlockReason(user); //user ka hotel officer se approve hai ya nahi "yeh check krt hai"
        if (blocked != null) {
            return "redirect:/login?" + blocked;
        }
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.COOKIE_NAME, token)
                .httpOnly(true)
                .path("/")
                .maxAge(jwtUtil.expirationSeconds())
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/dashboard";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }


    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult result, Model model) {

        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form);
        } catch (BusinessException e) {

            model.addAttribute("error", e.getMessage());
            return "register";
        }

        return form.getRole() == Role.MANAGER ? "redirect:/login?pending" : "redirect:/login?registered";
    }

    static String loginBlockReason(User user) {
        if (user.getRole() == Role.OFFICER || user.getHotel() == null) {
            return null;
        }
        ApprovalStatus st = user.getHotel().getApprovalStatus();
        if (st == ApprovalStatus.REJECTED) return "rejected";
        if (st != ApprovalStatus.APPROVED) return "pending";
        return null;
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("message", "You do not have permission to view this page");
        return "error";
    }
}
