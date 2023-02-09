package org.zj.coin.config.common.vo;

import java.math.BigDecimal;
import lombok.Data;
import org.zj.coin.config.common.po.UserSecret;

/**
 * 策略交易信息用户信息，还有最大资金使用比例
 *
 * @author ZhangJun
 */
@Data
public class UserStrategyRateVo extends UserSecret {

  /**
   * 最大资金使用比例
   */
  private BigDecimal maxAssetRate;
}
