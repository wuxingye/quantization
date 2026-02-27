package com.quant.web.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quant.common.domain.Result;
import com.quant.system.entity.SysRole;
import com.quant.system.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "获取角色列表")
    @GetMapping("/list")
    public Result<List<SysRole>> getRoleList() {
        return Result.success(sysRoleService.list(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getDeleted, 0)
                        .orderByAsc(SysRole::getRoleSort)
        ));
    }

    @Operation(summary = "获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> getRoleById(@PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    @Operation(summary = "新增角色")
    @PostMapping
    public Result<Void> createRole(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    @Operation(summary = "修改角色")
    @PutMapping
    public Result<Void> updateRole(@RequestBody SysRole role) {
        sysRoleService.updateById(role);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setDeleted(1);
        sysRoleService.updateById(role);
        return Result.success();
    }
}
