package org.zj.coin.configweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.Strategy;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.vo.UserStrategyRateVo;
import org.zj.coin.configweb.dao.UserStrategyRateMapper;
import org.zj.coin.configweb.dao.StrategyMapper;

/**
 * @author ZhangJun
 */
@Service
public class StrategyService {

  @Autowired
  private StrategyMapper strategyMapper;
  @Autowired
  private UserStrategyRateMapper userStrategyRateMapper;

  /**
   * 根据策略编码获取策略信息
   *
   * @param strategyCode
   * @return
   */
  public Strategy detail(String strategyCode) {
    return strategyMapper
        .selectOne(Wrappers.<Strategy>lambdaQuery().eq(Strategy::getCode, strategyCode));
  }

  /**
   * 获取资金使用比例
   *
   * @param userSecretId
   * @param strategyCode
   * @return
   */
  public UserStrategy getStrategyRate(Long userSecretId, String strategyCode) {
    return userStrategyRateMapper.selectOne(Wrappers.<UserStrategy>lambdaQuery()
        .eq(UserStrategy::getUserSecretId, userSecretId)
        .eq(UserStrategy::getStrategyCode, strategyCode));
  }

  /**
   * 获得启用了这个策略的用户列表
   *
   * @param strategyCode
   * @return
   */
  public List<UserStrategyRateVo> getUserStrategyRateList(String strategyCode) {
    return userStrategyRateMapper.selectStrateRateList(strategyCode);
  }


}
