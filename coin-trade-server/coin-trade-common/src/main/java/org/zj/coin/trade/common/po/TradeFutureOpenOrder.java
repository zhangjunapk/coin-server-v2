package org.zj.coin.trade.common.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;

/**
 * u本位合约订单(开仓订单)
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureOpenOrder {

  /**
   * 交易订单id
   */
  @TableId(type = IdType.AUTO)
  private Long id;
  /**
   * 用户id
   */
  private Long userId;
  /**
   * 策略编码
   */
  private String strategyCode;
  /**
   * 交易对
   */
  private String symbol;
  /**
   * 自定义订单id
   */
  private String customOrderId;
  /**
   * 买入还是卖出
   */
  private String side;
  /**
   * 多空方向
   */
  private String positionSide;
  /**
   * 交易所
   */
  private String exchange;
  /**
   * 订单类型 止盈单，止损单，市价单，限价单
   */
  private String type;
  /**
   * 平均开仓价格
   */
  private BigDecimal price;
  /**
   * 止盈比例
   */
  private BigDecimal profitRate;
  /**
   * 止损比例
   */
  private BigDecimal stopRate;
  /**
   * 开仓单的杠杆
   */
  private Integer leverage;
  /**
   * 订单交易花费多少u
   */
  private BigDecimal cost;
  /**
   * 交易所生成的订单id
   */
  private String openOrderId;
  /**
   * 订单状态  0未成交 1已成交 2已取消
   *
   * @see TradeOrderStateEnum
   */
  private Integer state;
  /**
   * child order state 1未成交 2已成交 3已取消
   */
  private Integer childState;
  /**
   * 成交时间
   */
  private Date dealTime;
}
