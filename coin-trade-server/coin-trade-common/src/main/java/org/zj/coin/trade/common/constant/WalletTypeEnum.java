package org.zj.coin.trade.common.constant;

import java.util.Objects;
import lombok.Getter;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/21 10:28:33
 * @Contract: zhangjun.apk@gmail.com
 */
@Getter
public enum WalletTypeEnum {
  Not(-1),
  Funding(0),
  UMFuter(1);

  Integer code;

  WalletTypeEnum(Integer code) {
    this.code = code;
  }
  public static WalletTypeEnum of(Integer code){
    for (WalletTypeEnum value : values()) {
      if(Objects.equals(value.getCode(),code)){
        return value;
      }
    }
    return Not;
  }
}
