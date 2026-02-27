package com.quant.common.enums;

public enum TradeDirection {

    BUY(1, "买入"),
    SELL(2, "卖出");

    private final Integer code;
    private final String desc;

    TradeDirection(Integer code, String desc) {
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
