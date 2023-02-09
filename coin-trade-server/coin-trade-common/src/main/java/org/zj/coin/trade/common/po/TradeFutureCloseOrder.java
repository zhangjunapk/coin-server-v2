package org.zj.coin.trade.common.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import org.zj.coin.trade.common.constant.TradeFutureCloseOrderTypeEnum;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;

/**
 * usdt合约平仓订单
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureCloseOrder {

  /**
   * id
   */
  @TableId(type = IdType.AUTO)
  private Long id;
  /**
   * 平仓的价格
   */
  private BigDecimal price;
  /**
   * 这边给的订单id
   */
  private String customOrderId;
  /**
   * 交易所那边的订单id
   */
  private String openOrderId;
  /**
   * 开仓单id(自定义订单id)
   */
  private String parentCustomOrderId;
  /**
   * 止盈还是止损
   *
   * @see TradeFutureCloseOrderTypeEnum
   */
  private String type;
  /**
   * 平仓单状态
   *
   * @see TradeOrderStateEnum
   */
  private Integer state;
  /**
   * 成交时间
   */
  private Date dealTime;
}
