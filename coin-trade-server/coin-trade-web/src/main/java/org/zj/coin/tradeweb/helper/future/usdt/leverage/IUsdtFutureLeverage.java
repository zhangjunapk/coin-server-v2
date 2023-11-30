package org.zj.coin.tradeweb.helper.future.usdt.leverage;

import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.ExchangeEnum;

/**
 * @author ZhangJun
 */

public interface IUsdtFutureLeverage {

  ExchangeEnum accept();

  /**
   * 获取指定用户，指定交易对的杠杆
   *
   * @param userSecret
   * @param symbol
   * @return
   */
  Integer getLeverage(UserSecret userSecret, String symbol);
}
