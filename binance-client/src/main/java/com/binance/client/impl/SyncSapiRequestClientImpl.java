package com.binance.client.impl;

import com.binance.client.SyncSapiRequestClient;
import com.binance.client.model.trade.SapiFundingAsset;
import com.binance.client.model.trade.SapiTransfer;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 18:12:29
 * @Contract: zhangjun.apk@gmail.com
 */
public class SyncSapiRequestClientImpl implements SyncSapiRequestClient {

  private final RestSApiRequestImpl requestImpl;

  SyncSapiRequestClientImpl(RestSApiRequestImpl requestImpl) {
    this.requestImpl = requestImpl;
  }

  @Override
  public List<SapiFundingAsset> getFundingAsset(String asset) {
    return RestApiInvoker.callSync(requestImpl.getFundingAsset(asset));
  }

  @Override
  public SapiTransfer transfer(String type, String asset, BigDecimal amount) {
    return RestApiInvoker.callSync(requestImpl.transfer(type,asset,amount));
  }
}
