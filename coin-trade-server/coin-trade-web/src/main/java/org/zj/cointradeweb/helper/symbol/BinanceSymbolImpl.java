package org.zj.cointradeweb.helper.symbol;

import com.binance.client.RequestOptions;
import com.binance.client.SyncRequestClient;
import com.binance.client.model.market.SymbolPrice;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.cointradeweb.constant.ExchangeEnum;

/**
 * @author ZhangJun
 */
@Component
public class BinanceSymbolImpl implements ISymbol {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public List<SymbolPrice> getLatestPrice() {
    //获得合约价格
    SyncRequestClient syncRequestClient = SyncRequestClient
        .create(null, null, new RequestOptions());
    return syncRequestClient.getSymbolPriceTicker(null);
  }

  @Override
  public SymbolPrice getLatestPrice(String symbol) {
    SyncRequestClient syncRequestClient = SyncRequestClient
        .create(null, null, new RequestOptions());
    List<SymbolPrice> symbolPriceTicker = syncRequestClient.getSymbolPriceTicker(symbol);
    if (!CollectionUtils.isEmpty(symbolPriceTicker)) {
      return symbolPriceTicker.get(0);
    }
    return new SymbolPrice();
  }
}
