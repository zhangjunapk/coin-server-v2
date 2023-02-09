package org.zj.coin.sdk.user.common.model;

import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class UserInfo {

  /**
   * 用户id
   */
  private Long userId;
  /**
   * 用户账号
   */
  private String account;
  /**
   * 用户密码
   */
  private String password;
}
