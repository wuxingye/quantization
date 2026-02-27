package com.quant.system.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private UserInfo user;

    @Data
    public static class UserInfo {
        private Long id;
        private String username;
        private String nickname;
        private String avatar;
        private String email;
        private String phone;
    }
}
