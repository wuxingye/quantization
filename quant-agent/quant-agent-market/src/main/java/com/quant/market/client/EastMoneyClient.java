package com.quant.market.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.quant.market.entity.StockDaily;
import com.quant.market.entity.StockInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class EastMoneyClient {

    private static final String DAILY_KLINE_URL = "http://push2his.eastmoney.com/api/qt/stock/kline/get";
    private static final String STOCK_LIST_URL = "http://82.push2.eastmoney.com/api/qt/clist/get";
    
    private final RestTemplate restTemplate = new RestTemplate();

    public List<StockDaily> getDailyKline(String stockCode, LocalDate startDate, LocalDate endDate) {
        try {
            String secid = getSecId(stockCode);
            String url = String.format("%s?secid=%s&fields1=f1,f2,f3,f4,f5,f6&fields2=f51,f52,f53,f54,f55,f56,f57,f58,f59,f60,f61&klt=101&fqt=1&beg=%s&end=%s",
                    DAILY_KLINE_URL, secid,
                    startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                    endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")));
            
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);
            
            if (json == null || json.getJSONObject("data") == null) {
                return new ArrayList<>();
            }
            
            JSONArray klines = json.getJSONObject("data").getJSONArray("klines");
            List<StockDaily> result = new ArrayList<>();
            
            for (int i = 0; i < klines.size(); i++) {
                String kline = klines.getString(i);
                String[] parts = kline.split(",");
                if (parts.length >= 7) {
                    StockDaily daily = new StockDaily();
                    daily.setStockCode(stockCode);
                    daily.setTradeDate(LocalDate.parse(parts[0], DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    daily.setOpenPrice(new BigDecimal(parts[1]));
                    daily.setClosePrice(new BigDecimal(parts[2]));
                    daily.setHighPrice(new BigDecimal(parts[3]));
                    daily.setLowPrice(new BigDecimal(parts[4]));
                    daily.setVolume(new BigDecimal(parts[5]));
                    daily.setAmount(new BigDecimal(parts[6]));
                    if (parts.length >= 8) {
                        daily.setChangePct(new BigDecimal(parts[7]));
                    }
                    if (parts.length >= 9) {
                        daily.setChangeAmt(new BigDecimal(parts[8]));
                    }
                    if (parts.length >= 10) {
                        daily.setTurnoverRate(new BigDecimal(parts[9]));
                    }
                    result.add(daily);
                }
            }
            return result;
        } catch (Exception e) {
            log.error("获取日线数据失败: stockCode={}", stockCode, e);
            return new ArrayList<>();
        }
    }

    public List<StockInfo> getStockList(String market) {
        try {
            String marketCode = "SH".equals(market) ? "1" : "0";
            String url = String.format("%s?pn=1&pz=5000&po=1&np=1&fltt=2&invt=2&fid=f3&fs=m:%s+t:23,m:%s+t:80&fields=f12,f14,f2,f3,f4,f5,f6,f7,f8,f9,f10",
                    STOCK_LIST_URL, marketCode, marketCode);
            
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);
            
            if (json == null || json.getJSONObject("data") == null) {
                return new ArrayList<>();
            }
            
            JSONArray items = json.getJSONObject("data").getJSONArray("diff");
            List<StockInfo> result = new ArrayList<>();
            
            for (int i = 0; i < items.size(); i++) {
                JSONObject item = items.getJSONObject(i);
                StockInfo stock = new StockInfo();
                stock.setStockCode(item.getString("f12"));
                stock.setStockName(item.getString("f14"));
                stock.setMarket(market);
                result.add(stock);
            }
            return result;
        } catch (Exception e) {
            log.error("获取股票列表失败: market={}", market, e);
            return new ArrayList<>();
        }
    }

    public BigDecimal getRealtimePrice(String stockCode) {
        try {
            String secid = getSecId(stockCode);
            String url = String.format("http://push2.eastmoney.com/api/qt/stock/get?secid=%s&fields=f43,f169,f170,f46,f44,f51,f168,f47,f48", secid);
            
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSON.parseObject(response);
            
            if (json == null || json.getJSONObject("data") == null) {
                return null;
            }
            
            JSONObject data = json.getJSONObject("data");
            return data.getBigDecimal("f43");
        } catch (Exception e) {
            log.error("获取实时价格失败: stockCode={}", stockCode, e);
            return null;
        }
    }

    private String getSecId(String stockCode) {
        if (stockCode.startsWith("6")) {
            return "1." + stockCode;
        } else {
            return "0." + stockCode;
        }
    }
}
