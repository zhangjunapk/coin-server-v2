package org.zj.coin.userapiweb.model;

import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class UserLoginRequest {

  /**
   * 用户账号
   */
  private String account;
  /**
   * 用户密码
   */
  private String password;
}
