package org.zj.cointradeweb.helper;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeweb.constant.ExchangeEnum;
import org.zj.cointradeweb.helper.future.usdt.wallet.IWallet;

/**
 * @author ZhangJun
 */
@Component
public class WalletHelper {

  @Autowired
  private List<IWallet> walletList;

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
  public BigDecimal getUsdtFutureAvailableBalance(UserSecret userSecret, String symbol) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    IWallet iWallet = map.get(of);
    return iWallet.getBalance(userSecret, symbol);
  }
}
