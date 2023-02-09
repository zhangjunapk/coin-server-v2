package org.zj.cointradeweb.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * @author ZhangJun
 */
@Getter
public enum ContractTypeEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * usdt合约
   */
  FUTURE_U(1),
  /**
   * 币本位合约
   */
  FUTURE_M(2),
  /**
   * 现货
   */
  SPOT(3),
  /**
   * 欧式期权
   */
  OPTIONS(4);
  Integer code;

  ContractTypeEnum(Integer code) {
    this.code = code;
  }

  public static ContractTypeEnum of(Integer code) {
    for (ContractTypeEnum contractTypeEnum : values()) {
      if (Objects.equals(contractTypeEnum.getCode(), code)) {
        return contractTypeEnum;
      }
    }
    return Not;
  }
}
