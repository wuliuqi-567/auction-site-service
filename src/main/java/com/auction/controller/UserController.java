package com.auction.controller;

import com.auction.dto.LoginDTO;
import com.auction.dto.RegisterDTO;
import com.auction.entity.User;
import com.auction.service.UserService;
import com.auction.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Api(tags = "用户模块")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @ApiOperation("登录")
    public Result<?> login(@Valid @RequestBody LoginDTO dto) {
        Map<String, Object> data = userService.login(dto);
        return Result.success(data);
    }

    @PostMapping("/register")
    @ApiOperation("注册")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @GetMapping("/info")
    @ApiOperation("获取当前用户信息")
    public Result<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    @PutMapping("/update")
    @ApiOperation("更新用户信息")
    public Result<?> updateUser(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        userService.updateUser(user);
        return Result.success();
    }

    @PostMapping("/reset-admin")
    @ApiOperation("重置管理员密码（临时）")
    public Result<?> resetAdmin() {
        userService.resetAdminPassword();
        return Result.success("管理员密码已重置为 admin123");
    }
}
