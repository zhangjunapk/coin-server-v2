package org.zj.coin.trade.common.mq;

import java.math.BigDecimal;
import lombok.Data;

/**
 * usdt合约交易的开仓mq参数
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureOpenMq extends TradeMq {

  /**
   * 仓位方向
   */
  private String positionSide;
  /**
   * 买入还是卖出
   */
  private String side;
  /**
   * 止盈比例 python那边传过来
   */
  private BigDecimal profitRate;
  /**
   * 止损比例 python那边传过来
   */
  private BigDecimal stopRate;
  /**
   * 交易类型 market市价 limit 限价
   */
  private String type;
  /**
   * 交易价格
   */
  private BigDecimal price;

  /**
   * 生成的开仓单的订单id
   */
  private String parentCustomOrderId;
}
