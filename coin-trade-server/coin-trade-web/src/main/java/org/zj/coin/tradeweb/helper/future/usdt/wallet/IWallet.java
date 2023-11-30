package org.zj.coin.tradeweb.helper.future.usdt.wallet;

import java.math.BigDecimal;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.ExchangeEnum;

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

  /**
   * get asset balance
   * @param userSecret
   * @param symbol
   * @return
   */
  BigDecimal getFundingAsset(UserSecret userSecret,String symbol);

  /**
   * user transfer
   * @param fromType
   * @param toType
   * @param amount
   * @return
   */
  boolean transfer(UserSecret userSecret,Integer fromType, Integer toType, String symbol,BigDecimal amount);
}
