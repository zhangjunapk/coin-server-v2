package org.zj.coin.tradeapi.common.request;

import lombok.Data;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */
@Data
public class PositionListRequest extends UserInfo {
  private Long userSecretId;
  /**
   * 交易策略编码
   */
  private String strategyCode;
}
