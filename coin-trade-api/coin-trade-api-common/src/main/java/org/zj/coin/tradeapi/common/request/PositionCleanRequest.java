package org.zj.coin.tradeapi.common.request;

import lombok.Data;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */
@Data
public class PositionCleanRequest extends UserInfo {

  /**
   * 策略编码
   */
  private String strategyCode;
  /**
   * 开仓订单记录id
   */
  private Long id;
}
