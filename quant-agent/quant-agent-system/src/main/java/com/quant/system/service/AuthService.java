package com.quant.system.service;

import com.quant.system.dto.LoginRequest;
import com.quant.system.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout();

    LoginResponse.UserInfo getCurrentUser();
}
