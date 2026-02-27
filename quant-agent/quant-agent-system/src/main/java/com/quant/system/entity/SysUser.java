package com.quant.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private Long deptId;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String gender;
    private String avatar;
    private String password;
    private Integer status;
    private String loginIp;
    private java.time.LocalDateTime loginDate;
}
