package org.zj.coin.anlysisapicommon.po;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class AnalysisTradeFutureUsdtProfitRecord {
    private Long id;
    private Long userSecretId;
    private Integer exchange;
    private String strategyCode;
    private String symbol;
    private Long openRecordId;
    private String openOrderId;
    private String closeOrderId;
    private Date openTime;
    private Date closeTime;
    private BigDecimal profit;
}
