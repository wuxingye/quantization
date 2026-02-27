package com.quant.web.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quant.system.entity.SysUser;
import com.quant.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/util")
@RequiredArgsConstructor
public class PasswordUtilController {

    private final PasswordEncoder passwordEncoder;
    private final SysUserMapper sysUserMapper;

    @GetMapping("/encode")
    public String encodePassword(@RequestParam(value = "password") String password) {
        return passwordEncoder.encode(password);
    }

    @GetMapping("/init-admin")
    public String initAdminPassword() {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin")
        );
        if (user != null) {
            user.setPassword(passwordEncoder.encode("123456"));
            sysUserMapper.updateById(user);
            return "Admin password updated successfully!";
        }
        return "Admin user not found!";
    }
}
