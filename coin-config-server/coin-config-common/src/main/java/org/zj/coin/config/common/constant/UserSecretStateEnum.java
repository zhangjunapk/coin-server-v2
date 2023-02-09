package org.zj.coin.config.common.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * 用户秘钥配置状态
 *
 * @author ZhangJun
 */
@Getter
public enum UserSecretStateEnum {
  /**
   * 未匹配
   */
  Not(-1),
  /**
   * 禁用
   */
  Disable(0),
  /**
   * 启用
   */
  Enable(1);

  Integer code;

  UserSecretStateEnum(Integer code) {
    this.code = code;
  }

  public static UserSecretStateEnum of(Integer code) {
    for (UserSecretStateEnum userSecretStateEnum : values()) {
      if (Objects.equals(userSecretStateEnum.getCode(), code)) {
        return userSecretStateEnum;
      }
    }
    return Not;
  }
}
