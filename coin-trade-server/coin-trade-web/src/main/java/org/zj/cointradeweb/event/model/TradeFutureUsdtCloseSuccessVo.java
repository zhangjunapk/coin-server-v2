package org.zj.cointradeweb.event.model;

import lombok.Data;
import org.zj.coin.trade.common.mq.TradeFutureCloseMq;

/**
 * 平仓成功
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureUsdtCloseSuccessVo extends TradeFutureCloseMq {

  /**
   * 自定义订单id
   */
  private String customOrderId;
  /**
   * 交易所那边的订单id
   */
  private String openOrderId;
  /**
   * 开仓单的id(这边的自定义订单id)
   */
  private String parentCustomOrderId;

}
