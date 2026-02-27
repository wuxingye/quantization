package com.quant.web.controller.system;

import com.quant.common.domain.PageResult;
import com.quant.common.domain.Result;
import com.quant.system.dto.UserCreateRequest;
import com.quant.system.dto.UserQueryRequest;
import com.quant.system.dto.UserUpdateRequest;
import com.quant.system.entity.SysUser;
import com.quant.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取用户列表")
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(UserQueryRequest request) {
        return Result.success(userService.listUsers(request));
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getInfo(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody UserCreateRequest request) {
        userService.createUser(request);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping
    public Result<Void> edit(@Valid @RequestBody UserUpdateRequest request) {
        userService.updateUser(request);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPwd")
    public Result<Void> resetPwd(@RequestParam(value = "id") Long id, @RequestParam(value = "newPassword") String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }

    @Operation(summary = "修改用户状态")
    @PutMapping("/changeStatus")
    public Result<Void> changeStatus(@RequestParam(value = "id") Long id, @RequestParam(value = "status") Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }
}
