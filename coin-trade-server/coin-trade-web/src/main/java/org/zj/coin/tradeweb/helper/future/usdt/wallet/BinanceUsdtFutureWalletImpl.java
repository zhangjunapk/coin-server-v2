package org.zj.coin.tradeweb.helper.future.usdt.wallet;

import com.alibaba.fastjson.JSON;
import com.binance.client.RequestOptions;
import com.binance.client.SapiRequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.SyncSapiRequestClient;
import com.binance.client.model.trade.AccountBalance;
import com.binance.client.model.trade.SapiFundingAsset;
import com.binance.client.model.trade.SapiTransfer;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.WalletTypeEnum;
import org.zj.coin.trade.common.constant.ExchangeEnum;

/**
 * 币安获取usdt合约钱包的余额
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class BinanceUsdtFutureWalletImpl implements IWallet {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public BigDecimal getBalance(UserSecret userSecret, String symbol) {
    RequestOptions options = new RequestOptions();
    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(userSecret.getAk(), userSecret.getSk(),
            options);
    //usdt合约
    List<AccountBalance> balance = syncFapiRequestClient.getBalance();
    for (AccountBalance accountBalance : balance) {
      if (Objects.equals(accountBalance.getAsset(), symbol)) {
        return accountBalance.getAvailableBalance();
      }
    }
    return BigDecimal.ZERO;
  }

  @Override
  public BigDecimal getFundingAsset(UserSecret userSecret, String symbol) {
    SapiRequestOptions options = new SapiRequestOptions();
    SyncSapiRequestClient syncRequestClient = SyncSapiRequestClient
        .create(userSecret.getAk(), userSecret.getSk(), options);
    //usdt合约
    List<SapiFundingAsset> balance = syncRequestClient.getFundingAsset(symbol);
    for (SapiFundingAsset accountBalance : balance) {
      if (Objects.equals(accountBalance.getAsset(), symbol)) {
        return accountBalance.getFree();
      }
    }
    return BigDecimal.ZERO;
  }

  @Override
  public boolean transfer(UserSecret userSecret,Integer fromType, Integer toType, String symbol,BigDecimal amount) {
    String transferType = getTransferType(fromType, toType);
    if (Objects.equals(transferType, "-1")) {
      log.info("transfer type not match");
      return false;
    }
    SapiRequestOptions options = new SapiRequestOptions();
    SyncSapiRequestClient syncRequestClient = SyncSapiRequestClient
        .create(userSecret.getAk(), userSecret.getSk(), options);
    SapiTransfer transfer = syncRequestClient.transfer(transferType, symbol, amount);
    log.info("transfer response:{}", JSON.toJSONString(transfer));
    return Objects.nonNull(transfer)&&Objects.nonNull(transfer.getTranId());
  }

  private String getTransferType(Integer fromType, Integer toType) {
    WalletTypeEnum from = WalletTypeEnum.of(fromType);
    WalletTypeEnum to = WalletTypeEnum.of(toType);
    if (Objects.equals(from, WalletTypeEnum.Funding) && Objects
        .equals(to, WalletTypeEnum.UMFuter)) {
      //funding transfer to umfuture
      return "FUNDING_UMFUTURE";
    }
    return "-1";
  }

}
