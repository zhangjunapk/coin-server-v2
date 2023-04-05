package org.zj.coin.configweb.server;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zj.coin.config.common.po.Strategy;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.config.common.vo.UserStrategyRateVo;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.configweb.service.StrategyService;
import org.zj.coin.configweb.service.SymbolService;
import org.zj.coin.configweb.service.UserService;

/**
 * @author ZhangJun
 */
@RestController
public class ConfigServer implements ConfigFeign {

  @Autowired
  private StrategyService strategyService;
  @Autowired
  private SymbolService symbolService;
  @Autowired
  private UserService userService;

  /**
   * 获取策略详情
   *
   * @param strategyCode
   * @return
   */
  @Override
  @GetMapping("/strategy/detail")
  public Strategy detail(@RequestParam("code") String strategyCode) {
    return strategyService.detail(strategyCode);
  }

  /**
   * 获取所有交易对
   *
   * @return
   */
  @Override
  @GetMapping("/symbol/getSymbolList")
  public List<Symbol> getSymbolList() {
    return symbolService.getSymbolList();
  }

  /**
   * 获取策略资金使用比例
   *
   * @param userSecretId
   * @param strategyCode
   * @return
   */
  @Override
  @GetMapping("/user/strategyRate")
  public UserStrategy getStrategyRate(@RequestParam("userSecretId") Long userSecretId,
      @RequestParam("strategyCode") String strategyCode) {
    return strategyService.getStrategyRate(userSecretId, strategyCode);
  }

  /**
   * 获得启用了这个策略的用户列表
   *
   * @param strategyCode
   * @return
   */
  @Override
  @GetMapping("/user/strategyRateList")
  public List<UserStrategyRateVo> getUserStrategyRateList(
      @RequestParam("strategyCode") String strategyCode) {
    return strategyService.getUserStrategyRateList(strategyCode);
  }

  /**
   * 获取用户的秘钥列表
   *
   * @param userSecretIds
   * @return
   */
  @Override
  @GetMapping("/user/userSecrets")
  public List<UserSecret> getUserSecrets(@RequestParam(value = "userSecretIds",required = false) List<Long> userSecretIds) {
    return userService.getUserSecrets(userSecretIds);
  }

  @Override
  @GetMapping("/user/userSecretsByUserId")
  public List<UserSecret> getUserSecretsByUser(@RequestParam("userId") Long userId) {
    return userService.getUserSecretsByUserId(userId);
  }

  /**
   * 获取单个用户的秘钥信息
   *
   * @param userSecretId
   * @return
   */
  @Override
  @GetMapping("/user/userSecret")
  public UserSecret getUserSecret(@RequestParam("userSecretId") Long userSecretId) {
    return userService.getUserSecret(userSecretId);
  }


  /**
   * 获取用户启用的策略
   * @param userSecretId
   * @return
   */
  @Override
  @GetMapping("/user/userStrategy")
  public List<UserStrategy> getUserStrategy(@RequestParam("userSecretId") Long userSecretId) {
    return userService.getUserStrategy(userSecretId);
  }

  /**
   * incr asset rate
   * @param param
   */
  @Override
  @PostMapping("/user/incrAssetRate")
  public void incrAssetRate(UpdateAssetRateParam param) {
    userService.incrAssetRate(param);
  }
}
