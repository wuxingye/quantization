package com.quant.market.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.quant.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_info")
public class StockInfo extends BaseEntity {

    private String stockCode;
    private String stockName;
    private String market;
    private String industry;
    private String sector;
    private LocalDate listDate;
    private BigDecimal totalShare;
    private BigDecimal floatShare;
    private Integer status;
}
