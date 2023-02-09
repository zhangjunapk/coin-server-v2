package org.zj.cointradeweb.helper.future.usdt.wallet;

import com.binance.client.RequestOptions;
import com.binance.client.SyncRequestClient;
import com.binance.client.model.trade.AccountBalance;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeweb.constant.ExchangeEnum;

/**
 * 币安获取usdt合约钱包的余额
 *
 * @author ZhangJun
 */
@Component
public class BinanceUsdtFutureWalletImpl implements IWallet {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public BigDecimal getBalance(UserSecret userSecret, String symbol) {
    RequestOptions options = new RequestOptions();
    SyncRequestClient syncRequestClient = SyncRequestClient
        .create(userSecret.getAk(), userSecret.getSk(),
            options);
    //usdt合约
    List<AccountBalance> balance = syncRequestClient.getBalance();
    for (AccountBalance accountBalance : balance) {
      if (Objects.equals(accountBalance.getAsset(), symbol)) {
        return accountBalance.getWithdrawAvailable();
      }
    }
    return BigDecimal.ZERO;
  }
}
