package org.zj.coin.config.common.po;

import lombok.Data;
import org.zj.coin.config.common.constant.ExchangeEnum;
import org.zj.coin.config.common.constant.UserSecretStateEnum;

/**
 * 用户秘钥信息
 *
 * @author ZhangJun
 */
@Data
public class UserSecret {

  /**
   * ID
   */
  private Long id;
  /**
   * userId
   */
  private Long userId;
  /**
   * 交易所类型
   *
   * @see ExchangeEnum
   */
  private Integer exchange;
  /**
   * 交易所的ak
   */
  private String ak;
  /**
   * 交易所的秘钥
   */
  private String sk;
  /**
   * 状态
   *
   * @see UserSecretStateEnum
   */
  private Integer state;
}
