package org.zj.coin.tradeapi.common.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;

/**
 * @author ZhangJun
 */
@Data
public class PositionInfo {

  /**
   * 交易对
   */
  private String symbol;
  /**
   * 仓位方向
   */
  private String positionSide;
  /**
   * 仓位保证金价值
   */
  private BigDecimal cost;
  /**
   * 盈利多少
   */
  private BigDecimal profit;

  /**
   * 开仓单
   */
  private TradeFutureOpenOrder openOrder;
  /**
   * 平仓单
   */
  private List<TradeFutureCloseOrder> closeOrders;

}
