package org.zj.coin.trade.common.po;

import lombok.Data;

@Data
public class TradeFutureOpenFilter {

    /**
     * id
     */
    private Integer id;
    /**
     * 用户id
     */
    private Integer userId;
    /**
     * 策略code
     */
    private String strategyCode;
    /**
     * 开仓过滤器
     */
    private String filter;
    /**
     * 状态0禁用 1启用
     */
    private Integer state;
}
