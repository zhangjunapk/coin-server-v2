package org.zj.coin.anlysisapicommon.po;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AnalysisTradeFutureUsdtProfitStatistics {
    private Long id;
    private Long userSecretId;
    private String strategyCode;
    private String date;
    private BigDecimal profit;
}
