package org.zj.coin.tradeapi.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.sdk.user.common.model.UserInfo;

import java.util.List;

@Service
public class UserSecretService {

  @Autowired
  private ConfigFeign configFeign;

  public List<UserSecret> getUserSecretList(UserInfo userInfo) {
    return configFeign.getUserSecretsByUser(userInfo.getUserId());
  }
}
