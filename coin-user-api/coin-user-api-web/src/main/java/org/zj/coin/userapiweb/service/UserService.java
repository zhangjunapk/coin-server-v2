package org.zj.coin.userapiweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.gson.Gson;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.jose4j.lang.JoseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.sdk.result.common.exception.BusinessException;
import org.zj.coin.sdk.user.common.model.UserInfo;
import org.zj.coin.sdk.user.common.util.JwtUtil;
import org.zj.coin.sdk.user.common.util.PasswordUtil;
import org.zj.coin.userapiweb.dao.UserInfoMapper;
import org.zj.coin.userapiweb.model.UserLoginRequest;
import org.zj.coin.userapiweb.model.UserStrategyRequest;
import org.zj.coin.userapiweb.model.UserTokenResponse;

/**
 * @author ZhangJun
 */
@Slf4j
@Service
public class UserService {

  @Autowired
  private UserInfoMapper userInfoMapper;
  @Autowired
  private ConfigFeign configFeign;

  /**
   * 用户登录
   *
   * @param userLoginRequest
   * @return
   */
  public UserTokenResponse login(UserLoginRequest userLoginRequest) throws JoseException {
    UserInfo userInfo = userInfoMapper.selectOne(
        Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getAccount, userLoginRequest.getAccount()));
    if (Objects.isNull(userInfo)) {
      throw new BusinessException("找不到用户信息");
    }
    String password = userLoginRequest.getPassword();
    boolean match = new PasswordUtil().isMatch(password, userInfo.getPassword());
    if (match) {
      //密码不外露
      userInfo.setPassword(null);
      String token = new JwtUtil().key(JwtUtil.getAesKey(userInfo.getAccount())).getToken(userInfo);
      UserTokenResponse userTokenResponse = new UserTokenResponse();
      userTokenResponse.setToken(token);
      return userTokenResponse;
    } else {
      throw new BusinessException("用户账号和密码不匹配");
    }
  }


  /**
   * 获取用户启用的策略列表
   *
   * @param request
   * @return
   */
  public List<UserStrategy> strategyList(UserStrategyRequest request) {
    return configFeign.getUserStrategy(request.getUserSecretId());
  }
}
