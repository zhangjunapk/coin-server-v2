package org.zj.coin.config.common.request;

import lombok.Data;

@Data
public class UpdateAssetRateParam {
    private Long userSecretId;
    private String strategyCode;
    private Double rateIncr;
}
