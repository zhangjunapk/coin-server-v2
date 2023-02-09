package org.zj.coin.trade.common.mq;

import java.math.BigDecimal;
import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class TradeMq {

  /**
   * 策略编码
   */
  private String strategyCode;
  /**
   * 交易对
   */
  private String symbol;
  /**
   * 本次交易本金
   */
  private BigDecimal cost;

}
