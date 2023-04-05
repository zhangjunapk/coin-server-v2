package org.zj.coin.configweb.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.configweb.dao.UserSecretMapper;
import org.zj.coin.configweb.dao.UserStrategyMapper;
import org.zj.coin.configweb.dao.UserStrategyRateMapper;

/**
 * @author ZhangJun
 */
@Slf4j
@Service
public class UserService {

  @Autowired
  private UserSecretMapper userSecretMapper;
  @Autowired
  private UserStrategyMapper userStrategyMapper;
  @Autowired
  private UserStrategyRateMapper userStrategyRateMapper;


  /**
   * 获取用户秘钥列表
   *
   * @param userSecretIds
   * @return
   */
  public List<UserSecret> getUserSecrets(List<Long> userSecretIds) {
    LambdaQueryWrapper<UserSecret> userSecretLambdaQueryWrapper = Wrappers.<UserSecret>lambdaQuery();
    if(!CollectionUtils.isEmpty(userSecretIds)){
      userSecretLambdaQueryWrapper.in(UserSecret::getId, userSecretIds);
    }
    return userSecretMapper
        .selectList(userSecretLambdaQueryWrapper);
  }

  /**
   * 获取单个用户的秘钥信息
   *
   * @param userSecretId
   * @return
   */
  public UserSecret getUserSecret(Long userSecretId) {
    return userSecretMapper.selectById(userSecretId);
  }

  /**
   * 获取用户启用的策略
   *
   * @param userSecretId
   * @return
   */
  public List<UserStrategy> getUserStrategy(Long userSecretId) {
    return userStrategyMapper.selectList(Wrappers.<UserStrategy>lambdaQuery()
        .eq(UserStrategy::getUserSecretId, userSecretId));
  }

  /**
   * incr asset rate
   * @param param
   */
  public void incrAssetRate(UpdateAssetRateParam param) {
    Long strategyCount = userStrategyRateMapper.selectCount(Wrappers.<UserStrategy>lambdaQuery().eq(UserStrategy::getUserSecretId, param.getUserSecretId()));
    if(Objects.isNull(strategyCount)||Objects.equals(0L,strategyCount)){
      log.info("strategy count is zero,userSecretId:{}",param.getUserSecretId());
      return;
    }
    BigDecimal avgRate = BigDecimal.ONE
            .divide(BigDecimal.valueOf(strategyCount),2, RoundingMode.FLOOR);

    BigDecimal shouldMin =avgRate.divide(BigDecimal.valueOf(2),RoundingMode.FLOOR);
    BigDecimal shouldMax = avgRate.multiply(BigDecimal.valueOf(2));

    log.info("set assetRate,userSecretId:{} symbol:{},incr:{}", param.getUserSecretId(), param.getStrategyCode(),param.getRateIncr());
    int i = userStrategyRateMapper.incrAssetRate(param.getUserSecretId(), param.getStrategyCode(),
        param.getRateIncr(), shouldMax.doubleValue(), shouldMin.doubleValue());
    log.info("update result:{}",i>0);

  }

  public List<UserSecret> getUserSecretsByUserId(Long userId) {
    return userSecretMapper.selectList(Wrappers.<UserSecret>lambdaQuery().eq(UserSecret::getUserId,userId));
  }
}
