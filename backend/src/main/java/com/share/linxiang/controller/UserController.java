package com.share.linxiang.controller;

import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.User;
import com.share.linxiang.entity.CreditLog;
import com.share.linxiang.service.UserService;
import com.share.linxiang.service.CreditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CreditLogService creditLogService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.get("nickname");
        String phone = body.get("phone");
        return Result.success(userService.register(username, password, nickname, phone));
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        return Result.success(userService.login(username, password));
    }

    @GetMapping("/info")
    public Result<User> getInfo(HttpServletRequest request) {
        return Result.success(userService.getCurrentUser(getCurrentUserId(request)));
    }

    @PutMapping("/info")
    public Result<Void> updateInfo(HttpServletRequest request, @RequestBody Map<String, String> body) {
        userService.updateInfo(getCurrentUserId(request),
                body.get("nickname"), body.get("avatar"), body.get("phone"));
        return Result.success(null);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> body) {
        userService.updatePassword(getCurrentUserId(request),
                body.get("oldPassword"), body.get("newPassword"));
        return Result.success(null);
    }

    @GetMapping("/credit")
    public Result<List<CreditLog>> getCreditLogs(HttpServletRequest request) {
        return Result.success(creditLogService.getCreditLogs(getCurrentUserId(request)));
    }
}
