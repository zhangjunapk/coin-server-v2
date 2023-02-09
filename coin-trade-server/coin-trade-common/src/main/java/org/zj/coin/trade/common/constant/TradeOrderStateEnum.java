package org.zj.coin.trade.common.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * 交易订单状态枚举
 *
 * @author ZhangJun
 */
@Getter
public enum TradeOrderStateEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * 等待成交
   */
  WAIT(0),
  /**
   * 已经成交
   */
  Filled(1),
  /**
   * 已经取消
   */
  Cancel(2);
  Integer code;

  TradeOrderStateEnum(Integer code) {
    this.code = code;
  }

  public static TradeOrderStateEnum of(Integer code) {
    for (TradeOrderStateEnum tradeOrderStateEnum : values()) {
      if (Objects.equals(tradeOrderStateEnum.getCode(), code)) {
        return tradeOrderStateEnum;
      }
    }
    return Not;
  }
}
