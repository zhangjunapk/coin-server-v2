package org.zj.coin.config.common.po;

import lombok.Data;

/**
 * 交易策略
 *
 * @author ZhangJun
 */
@Data
public class Strategy {

  /**
   * 策略id
   */
  private Long id;
  /**
   * 策略编码
   */
  private String code;
  /**
   * 策略名
   */
  private String name;
}
