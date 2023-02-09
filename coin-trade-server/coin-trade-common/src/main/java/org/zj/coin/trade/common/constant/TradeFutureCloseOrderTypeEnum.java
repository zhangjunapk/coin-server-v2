package org.zj.coin.trade.common.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * usdt合约交易平仓订单类型枚举
 *
 * @author ZhangJun
 */
@Getter
public enum TradeFutureCloseOrderTypeEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * 止盈
   */
  Profit(0),
  /**
   * 止损
   */
  Stop(1);
  Integer code;

  TradeFutureCloseOrderTypeEnum(Integer code) {
    this.code = code;
  }

  public static TradeFutureCloseOrderTypeEnum of(Integer code) {
    for (TradeFutureCloseOrderTypeEnum tradeFutureCloseOrderTypeEnum : values()) {
      if (Objects.equals(tradeFutureCloseOrderTypeEnum.getCode(), code)) {
        return tradeFutureCloseOrderTypeEnum;
      }
    }
    return Not;
  }
}