package org.zj.coin.config.common.constant;


import java.util.Objects;
import lombok.Getter;

/**
 * 交易所枚举
 *
 * @author ZhangJun
 */
@Getter
public enum ExchangeEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * 币安
   */
  Binance(1);

  Integer code;

  ExchangeEnum(Integer code) {
    this.code = code;
  }

  public static ExchangeEnum of(Integer code) {
    for (ExchangeEnum exchangeEnum : values()) {
      if (Objects.equals(code, exchangeEnum.getCode())) {
        return exchangeEnum;
      }
    }
    return Not;
  }

}
