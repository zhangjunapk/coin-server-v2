package org.zj.coin.config.common.po;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 用户策略资金使用率配置
 *
 * @author ZhangJun
 */
@Data
public class UserStrategy {

  /**
   * id
   */
  private Long id;
  /**
   * 用户id
   */
  private Long userId;
  /**
   * 策略编码
   */
  private String strategyCode;

  /**
   * 最大资金使用比例
   */
  private BigDecimal maxAssetRate;
}
