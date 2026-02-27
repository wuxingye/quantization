package com.quant.system.service;

import com.quant.common.domain.PageResult;
import com.quant.system.dto.UserCreateRequest;
import com.quant.system.dto.UserQueryRequest;
import com.quant.system.dto.UserUpdateRequest;
import com.quant.system.entity.SysUser;

public interface UserService {

    PageResult<SysUser> listUsers(UserQueryRequest request);

    SysUser getUserById(Long id);

    SysUser getUserByUsername(String username);

    void createUser(UserCreateRequest request);

    void updateUser(UserUpdateRequest request);

    void deleteUser(Long id);

    void resetPassword(Long id, String newPassword);

    void updateStatus(Long id, Integer status);
}
