package org.zj.coin.configweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.configweb.dao.UserSecretMapper;
import org.zj.coin.configweb.dao.UserStrategyMapper;
import org.zj.coin.configweb.dao.UserStrategyRateMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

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

  /**
   * incr asset rate
   * @param param
   */
  public void incrAssetRate(UpdateAssetRateParam param) {
    Long strategyCount = userStrategyRateMapper.selectCount(Wrappers.<UserStrategy>lambdaQuery().eq(UserStrategy::getUserId, param.getUserId()));
    if(Objects.isNull(strategyCount)||Objects.equals(0L,strategyCount)){
      log.info("strategy count is zero,userId:{}",param.getUserId());
      return;
    }
    UserStrategy userStrategy = userStrategyRateMapper.selectOne(Wrappers.<UserStrategy>lambdaQuery()
            .eq(UserStrategy::getUserId, param.getUserId())
            .eq(UserStrategy::getStrategyCode, param.getStrategyCode()));
    if(Objects.isNull(userStrategy)){
      log.info("strategy not found,code:{},userId:{}",param.getStrategyCode(),param.getUserId());
      return;
    }
    BigDecimal avgRate = BigDecimal.ONE
            .divide(BigDecimal.valueOf(strategyCount),2, RoundingMode.FLOOR);

    BigDecimal shouldMin =avgRate.divide(BigDecimal.valueOf(2),RoundingMode.FLOOR);
    BigDecimal shouldMax = avgRate.multiply(BigDecimal.valueOf(2));

    BigDecimal afterRate = BigDecimal.valueOf(param.getRateIncr()).add(userStrategy.getMaxAssetRate());

    if(afterRate.compareTo(shouldMin)<=0){
      log.info("less min,incr rate:{},afterRate:{},minRate:{}",param.getRateIncr(),afterRate,shouldMin);
      afterRate=shouldMin;
    }else if(afterRate.compareTo(shouldMax) > 0){
      log.info("over max,incr rate:{},afterRate:{},maxRate:{}",param.getRateIncr(),afterRate,shouldMax);
      afterRate=shouldMax;
    }
    log.info("set assetRate,userId:{} symbol:{} from:{},to:{}", param.getUserId(), param.getStrategyCode(),userStrategy.getMaxAssetRate(), afterRate);
    userStrategyRateMapper.incrAssetRate(param);
  }
}
