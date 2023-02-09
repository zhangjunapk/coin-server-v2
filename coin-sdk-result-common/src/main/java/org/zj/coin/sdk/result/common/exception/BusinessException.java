package org.zj.coin.sdk.result.common.exception;

import lombok.Getter;
import org.zj.coin.sdk.result.common.constant.ExceptionCodeEnum;

/**
 * @author ZhangJun
 */
@Getter
public class BusinessException extends RuntimeException{

  private ExceptionCodeEnum code;

  public BusinessException(String message) {
    super(message);
  }

  public BusinessException(ExceptionCodeEnum codeEnum) {
    this.code = codeEnum;
  }
}
