package org.zj.coin.tradeweb.helper;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.ContractTypeEnum;
import org.zj.coin.trade.common.constant.RedisKeyConstant;
import org.zj.coin.trade.common.constant.WalletTypeEnum;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.tradeweb.helper.future.usdt.wallet.IWallet;

/**
 * @author ZhangJun
 */
@Slf4j
@Component
public class WalletHelper {

  @Autowired
  private List<IWallet> walletList;
  @Autowired
  private RedisTemplate<String, Double> redisTemplate;

  private Map<ExchangeEnum, IWallet> map;

  @PostConstruct
  private void init() {
    map = new EnumMap<>(ExchangeEnum.class);
    for (IWallet iWallet : walletList) {
      ExchangeEnum accept = iWallet.accept();
      map.put(accept, iWallet);
    }
  }

  /**
   * 获得usdt合约账户可用余额
   *
   * @param userSecret
   * @param symbol
   * @return
   */
  public BigDecimal getUsdtFutureAvailableBalance(UserSecret userSecret, String symbol,
      String strategyCode) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    IWallet iWallet = map.get(of);
    BigDecimal walletBalance = iWallet.getBalance(userSecret, symbol);
    log.info("wallet balance:{}", walletBalance);
    BigDecimal freezeBalance = getFreezeBalance(userSecret, ContractTypeEnum.FUTURE_U, "USDT",
        strategyCode);
    log.info("freezeBalance:{}", freezeBalance);
    return walletBalance.add(freezeBalance);
  }

  /**
   * get sapi funding asset
   *
   * @param userSecret
   * @param symbol
   * @return
   */
  public BigDecimal getFundingAsset(UserSecret userSecret, String symbol) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    IWallet iWallet = map.get(of);
    return iWallet.getFundingAsset(userSecret, symbol);
  }

  /**
   * user transfer
   *
   * @return
   */
  public boolean transfer(UserSecret userSecret,String strategyCode, Integer fromType, Integer toType, String symbol,
      BigDecimal amount) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    IWallet iWallet = map.get(of);
    incrFreezeAmount(toType, userSecret.getId(),strategyCode,amount);
    return iWallet.transfer(userSecret, fromType, toType, symbol, amount);
  }

  /**
   *
   * @param toType
   * @param userSecretId
   * @param strategyCode
   * @param amount
   * @return
   */
  public boolean incrFreezeAmount(Integer toType, Long userSecretId, String strategyCode,
      BigDecimal amount) {
    WalletTypeEnum toWalletType = WalletTypeEnum.of(toType);
    String key = MessageFormat
        .format(RedisKeyConstant.ASSET_FREEZE, toWalletType.getCode(), "USDT", userSecretId);
    log.info("incr freeze key:{}",key);
    Double increment = redisTemplate.opsForHash()
        .increment(key, strategyCode, amount.doubleValue());
    log.info("freeze balance update to:{}",increment);
    if(increment<0){
      redisTemplate.opsForHash().put(key,strategyCode,0D);
      log.info("too low,reset to zero");
    }
    return true;
  }

  /**
   * get freeze amount
   *
   * @param userSecret
   * @param contractTypeEnum
   * @param symbol
   * @param strategyCode
   * @return
   */
  private BigDecimal getFreezeBalance(UserSecret userSecret, ContractTypeEnum contractTypeEnum,
      String symbol, String strategyCode) {
    String key = MessageFormat
        .format(RedisKeyConstant.ASSET_FREEZE, contractTypeEnum.getCode(), symbol,
            userSecret.getId());
    log.info("freeze balance key:{}",key);
    Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
    if (CollectionUtils.isEmpty(entries)) {
      return BigDecimal.ZERO;
    }
    BigDecimal result = BigDecimal.ZERO;
    for (Entry<Object, Object> objectObjectEntry : entries.entrySet()) {
      Object key1 = objectObjectEntry.getKey();
      Object value = objectObjectEntry.getValue();
      if (Objects.equals(key1, strategyCode)) {
        result = result.add(new BigDecimal(String.valueOf(value)));
      } else {
        result = result.subtract(new BigDecimal(String.valueOf(value)));
      }
    }
    return result;
  }

}
