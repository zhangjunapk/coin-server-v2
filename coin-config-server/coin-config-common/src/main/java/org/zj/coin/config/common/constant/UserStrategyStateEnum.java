package org.zj.coin.config.common.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * 用户策略状态枚举
 *
 * @author ZhangJun
 */
@Getter
public enum UserStrategyStateEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * 启用
   */
  Enable(0),
  /**
   * 禁用
   */
  Disable(1);
  Integer code;

  UserStrategyStateEnum(Integer code) {
    this.code = code;
  }

  public static UserStrategyStateEnum of(Integer code) {
    for (UserStrategyStateEnum userStrategyStateEnum : values()) {
      if (Objects.equals(userStrategyStateEnum.getCode(), code)) {
        return userStrategyStateEnum;
      }
    }
    return Not;
  }
}
