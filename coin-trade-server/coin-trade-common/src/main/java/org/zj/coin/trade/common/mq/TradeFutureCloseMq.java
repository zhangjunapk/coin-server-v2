package org.zj.coin.trade.common.mq;

import java.math.BigDecimal;
import lombok.Data;

/**
 * usdt合约平仓mq参数
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureCloseMq extends TradeMq {

  /**
   * 买卖方向
   */
  private String side;
  /**
   * 持仓方向
   */
  private String positionSide;
  /**
   * 清仓百分比
   */
  private BigDecimal cleanPercent;

  /**
   * 交易类型 market市价 limit 限价
   */
  private String type;
  /**
   * 想要的交易的价格
   */
  private BigDecimal price;
}
