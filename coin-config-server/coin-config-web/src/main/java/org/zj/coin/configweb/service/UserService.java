package org.zj.coin.configweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.configweb.dao.UserSecretMapper;
import org.zj.coin.configweb.dao.UserStrategyMapper;

/**
 * @author ZhangJun
 */
@Service
public class UserService {

  @Autowired
  private UserSecretMapper userSecretMapper;
  @Autowired
  private UserStrategyMapper userStrategyMapper;

  /**
   * 获取用户秘钥列表
   *
   * @param userIds
   * @return
   */
  public List<UserSecret> getUserSecrets(List<Long> userIds) {
    return userSecretMapper
        .selectList(Wrappers.<UserSecret>lambdaQuery().in(UserSecret::getId, userIds));
  }

  /**
   * 获取单个用户的秘钥信息
   *
   * @param userId
   * @return
   */
  public UserSecret getUserSecret(Long userId) {
    return userSecretMapper.selectById(userId);
  }

  /**
   * 获取用户启用的策略
   *
   * @param userId
   * @return
   */
  public List<UserStrategy> getUserStrategy(Long userId) {
    return userStrategyMapper.selectList(Wrappers.<UserStrategy>lambdaQuery()
        .eq(UserStrategy::getUserId, userId));
  }
}
