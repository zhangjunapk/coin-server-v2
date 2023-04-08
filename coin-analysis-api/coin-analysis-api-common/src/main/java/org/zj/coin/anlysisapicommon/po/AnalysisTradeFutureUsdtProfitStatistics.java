package org.zj.coin.anlysisapicommon.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AnalysisTradeFutureUsdtProfitStatistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userSecretId;
    private String strategyCode;
    private String date;
    private BigDecimal profit;
}
