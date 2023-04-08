package org.zj.coin.userapiweb.controller;


import java.util.List;
import org.jose4j.lang.JoseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.userapiweb.model.UserLoginRequest;
import org.zj.coin.userapiweb.model.UserStrategyRequest;
import org.zj.coin.userapiweb.model.UserTokenResponse;
import org.zj.coin.userapiweb.service.UserSecretService;
import org.zj.coin.userapiweb.service.UserService;
import org.zj.coin.sdk.user.interceptor.annotation.InflateUser;
import org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck;
import org.zj.coin.sdk.user.common.constant.Permission;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */

@Controller
public class UserController {

  @Autowired
  private UserService userService;
  @Autowired
  private UserSecretService userSecretService;

  /**
   * 用户登录
   *
   * @return
   */
  @QueryMapping
  public UserTokenResponse login(@Argument UserLoginRequest request) throws JoseException {
    return userService.login(request);
  }

  /**
   * get user secretList
   * @param userInfo
   * @return
   */
  @PermissionCheck(Permission.LOGIN)
  @InflateUser
  @QueryMapping
  public List<UserSecret> getUserSecretList(@Argument UserInfo userInfo) {
    return userSecretService.getUserSecretList(userInfo);
  }

  /**
   * 获取用户的策略列表
   * @param userStrategyRequest
   * @return
   */
  @QueryMapping
  @InflateUser
  @PermissionCheck({Permission.LOGIN})
  public List<UserStrategy> userStrategy(@Argument UserStrategyRequest userStrategyRequest){
    return userService.strategyList(userStrategyRequest);
  }
}
