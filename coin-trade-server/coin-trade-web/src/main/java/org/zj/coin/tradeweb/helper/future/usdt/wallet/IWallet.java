package org.zj.coin.tradeweb.helper.future.usdt.wallet;

import java.math.BigDecimal;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.tradeweb.constant.ExchangeEnum;

/**
 * @author ZhangJun
 */
public interface IWallet {

  ExchangeEnum accept();

  /**
   * 获得可用余额
   *
   * @param userSecret
   * @return
   */
  BigDecimal getBalance(UserSecret userSecret, String symbol);
}
