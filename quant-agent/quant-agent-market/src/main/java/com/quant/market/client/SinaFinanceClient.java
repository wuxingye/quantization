package com.quant.market.client;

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
public class SinaFinanceClient {

    private static final String HISTORY_URL = "https://quotes.sina.cn/cn/api/json_v2.php/CN_MarketDataService.getKLineData";
    
    private final RestTemplate restTemplate = new RestTemplate();

    public List<StockDaily> getHistoryData(String stockCode, LocalDate startDate, LocalDate endDate) {
        try {
            String symbol = getSymbol(stockCode);
            String url = String.format("%s?symbol=%s&scale=240&ma=no&datalen=1000",
                    HISTORY_URL, symbol);
            
            String response = restTemplate.getForObject(url, String.class);
            if (response == null || response.contains("null")) {
                return new ArrayList<>();
            }
            
            List<StockDaily> result = new ArrayList<>();
            response = response.substring(1, response.length() - 1);
            String[] items = response.split("\\},\\{");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (String item : items) {
                item = item.replace("{", "").replace("}", "");
                String[] parts = item.split(",");
                if (parts.length >= 6) {
                    StockDaily daily = new StockDaily();
                    daily.setStockCode(stockCode);
                    
                    for (String part : parts) {
                        String[] kv = part.split(":");
                        if (kv.length == 2) {
                            String key = kv[0].replace("\"", "");
                            String value = kv[1].replace("\"", "");
                            
                            switch (key) {
                                case "day":
                                    daily.setTradeDate(LocalDate.parse(value, formatter));
                                    break;
                                case "open":
                                    daily.setOpenPrice(new BigDecimal(value));
                                    break;
                                case "high":
                                    daily.setHighPrice(new BigDecimal(value));
                                    break;
                                case "low":
                                    daily.setLowPrice(new BigDecimal(value));
                                    break;
                                case "close":
                                    daily.setClosePrice(new BigDecimal(value));
                                    break;
                                case "volume":
                                    daily.setVolume(new BigDecimal(value));
                                    break;
                            }
                        }
                    }
                    
                    if (daily.getTradeDate() != null && 
                            !daily.getTradeDate().isBefore(startDate) && 
                            !daily.getTradeDate().isAfter(endDate)) {
                        result.add(daily);
                    }
                }
            }
            return result;
        } catch (Exception e) {
            log.error("获取历史数据失败: stockCode={}", stockCode, e);
            return new ArrayList<>();
        }
    }

    public BigDecimal getRealtimePrice(String stockCode) {
        try {
            String symbol = getSymbol(stockCode);
            String url = String.format("http://hq.sinajs.cn/list=%s", symbol);
            
            String response = restTemplate.getForObject(url, String.class);
            if (response == null || response.contains("FAILED")) {
                return null;
            }
            
            String data = response.split("\"")[1];
            String[] parts = data.split(",");
            if (parts.length > 3) {
                return new BigDecimal(parts[3]);
            }
            return null;
        } catch (Exception e) {
            log.error("获取实时价格失败: stockCode={}", stockCode, e);
            return null;
        }
    }

    private String getSymbol(String stockCode) {
        if (stockCode.startsWith("6")) {
            return "sh" + stockCode;
        } else {
            return "sz" + stockCode;
        }
    }
}
