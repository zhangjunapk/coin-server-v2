package org.zj.coin.tradeweb.helper.symbol;

import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.model.market.SymbolPrice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.tradeweb.exception.PriceException;

import java.util.List;

/**
 * @author ZhangJun
 */
@Component
@Slf4j
public class BinanceSymbolImpl implements ISymbol {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public List<SymbolPrice> getLatestPrice() {
    //获得合约价格
    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(null, null, new RequestOptions());
    return syncFapiRequestClient.getSymbolPriceTicker(null);
  }

  @Override
  public SymbolPrice getLatestPrice(String symbol) {
    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(null, null, new RequestOptions());
    List<SymbolPrice> symbolPriceTicker = syncFapiRequestClient.getSymbolPriceTicker(symbol);
    if (!CollectionUtils.isEmpty(symbolPriceTicker)) {
      return symbolPriceTicker.get(0);
    }
    throw new PriceException("latestPrice get null");
  }
}
