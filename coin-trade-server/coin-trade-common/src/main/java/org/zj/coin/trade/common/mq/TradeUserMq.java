package org.zj.coin.trade.common.mq;

import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class TradeUserMq extends TradeMq {

  /**
   * 用户id
   */
  private Long userId;
  /**
   * 交易对
   */
  private Integer exchange;
  /**
   * sk
   */
  private String ak;
  /**
   * sk
   */
  private String sk;
}
