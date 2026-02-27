package com.quant.common.enums;

public enum OrderStatus {

    PENDING(0, "待提交"),
    SUBMITTED(1, "已提交"),
    PARTIAL_FILLED(2, "部分成交"),
    FILLED(3, "全部成交"),
    CANCELLED(4, "已撤单"),
    REJECTED(5, "已拒绝");

    private final Integer code;
    private final String desc;

    OrderStatus(Integer code, String desc) {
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
