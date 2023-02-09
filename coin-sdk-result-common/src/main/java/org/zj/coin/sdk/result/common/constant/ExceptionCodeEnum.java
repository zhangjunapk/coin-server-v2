package org.zj.coin.sdk.result.common.constant;

import lombok.Getter;

/**
 * @author ZhangJun
 */
@Getter
public enum ExceptionCodeEnum {
  NotLogin(401, "没有登录用户");

  Integer code;
  String msg;

  ExceptionCodeEnum(Integer code, String msg) {
    this.code = code;
    this.msg = msg;
  }
}
