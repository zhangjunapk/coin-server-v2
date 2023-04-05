package org.zj.cointradeproxy.feign.model.request;

import lombok.Data;

@Data
public class TradeFutureUsdtListRequest {
    private Long fromId;
    private Integer pageNum;
    private Integer pageSize;
}
