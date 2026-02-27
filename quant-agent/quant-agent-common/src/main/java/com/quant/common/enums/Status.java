package com.quant.common.enums;

public enum Status {

    NORMAL(0, "正常"),
    DISABLE(1, "禁用");

    private final Integer code;
    private final String desc;

    Status(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
