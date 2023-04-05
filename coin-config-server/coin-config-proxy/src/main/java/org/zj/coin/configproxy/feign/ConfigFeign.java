package org.zj.coin.configproxy.feign;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.zj.coin.config.common.po.Strategy;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.config.common.vo.UserStrategyRateVo;

/**
 * @author ZhangJun
 */
@FeignClient("coin-config-web")
public interface ConfigFeign {

  /**
   * 获取指定策略的信息
   *
   * @param strategyCode
   * @return
   */
  @GetMapping("/config/strategy/detail")
  Strategy detail(@RequestParam("code") String strategyCode);

  /**
   * 获取所有交易对信息
   *
   * @return
   */
  @GetMapping("/config/symbol/getSymbolList")
  List<Symbol> getSymbolList();

  /**
   * 获取指定用户secretId，指定策略的资金使用比例
   *
   * @param userSecretId
   * @param strategyCode
   * @return
   */
  @GetMapping("/config/user/strategyRate")
  UserStrategy getStrategyRate(@RequestParam("userSecretId") Long userSecretId,
      @RequestParam("strategyCode") String strategyCode);

  /**
   * 根据策略编码，获取每个用户的交易信息
   *
   * @param strategyCode
   * @return
   */
  @GetMapping("/config/user/strategyRateList")
  List<UserStrategyRateVo> getUserStrategyRateList(
      @RequestParam("strategyCode") String strategyCode);

  /**
   * 获取用户秘钥列表
   *
   * @param userIds
   * @return
   */
  @GetMapping("/config/user/userSecrets")
  List<UserSecret> getUserSecrets(@RequestParam(value = "userSecretIds",required = false) List<Long> userIds);

  /**
   * get userSecret list by userId
   * @param userId
   * @return
   */
  @GetMapping("/config/user/userSecretsByUserId")
  List<UserSecret> getUserSecretsByUser(@RequestParam("userId")Long userId);

  /**
   * 获取用户秘钥
   * @param userSecretId
   * @return
   */
  @GetMapping("/config/user/userSecret")
  UserSecret getUserSecret(@RequestParam("userSecretId") Long userSecretId);

  /**
   * 获取用户启用的策略
   * @param userSecretId
   * @return
   */
  @GetMapping("/config/user/userStrategy")
  List<UserStrategy> getUserStrategy(@RequestParam("userSecretId")Long userSecretId);

  /**
   * incr asset rate
   * @param param
   */
  @PostMapping("/config/user/incrAssetRate")
  void incrAssetRate(@RequestBody UpdateAssetRateParam param);
}
