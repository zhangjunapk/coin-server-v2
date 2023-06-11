package com.binance.client;

import com.binance.client.impl.BinanceApiInternalFactory;
import com.binance.client.model.trade.SapiFundingAsset;
import com.binance.client.model.trade.SapiTransfer;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 18:12:14
 * @Contract: zhangjun.apk@gmail.com
 */
public interface SyncSapiRequestClient {
  static SyncSapiRequestClient create(String apiKey, String secretKey, SapiRequestOptions options) {
    return BinanceApiInternalFactory
        .getInstance().createSapiSyncRequestClient(apiKey, secretKey, options);
  }

  List<SapiFundingAsset> getFundingAsset(String asset);

  SapiTransfer transfer(String type,String asset, BigDecimal amount);
}
