package org.zj.coin.sdk.resultrestfulcommon;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author ZhangJun
 */
@Data
@Accessors(chain = true)
public class Result<T> {

  private Integer code;
  private T data;
  private String msg;
}
