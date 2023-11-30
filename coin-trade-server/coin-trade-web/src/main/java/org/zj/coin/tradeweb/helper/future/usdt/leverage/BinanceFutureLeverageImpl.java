package org.zj.coin.tradeweb.helper.future.usdt.leverage;

import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.constant.BinanceApiConstants;
import com.binance.client.model.trade.AccountInformation;
import com.binance.client.model.trade.Position;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.ExchangeEnum;

/**
 * @author ZhangJun
 */
@Component
public class BinanceFutureLeverageImpl implements IUsdtFutureLeverage {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public Integer getLeverage(UserSecret userSecret, String symbol) {
    RequestOptions requestOptions;
    if(userSecret.getId()<=0){
      //test network
      requestOptions = new RequestOptions(
          BinanceApiConstants.FUTURE_USDT_API_BASE_MOCK_URL);
    }else{
      requestOptions=new RequestOptions();
    }

    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(userSecret.getAk(), userSecret.getSk(), requestOptions);
    AccountInformation accountInformation = syncFapiRequestClient.getAccountInformation();
    List<Position> positions = accountInformation.getPositions();
    for (Position position : positions) {
      if (Objects.equals(position.getSymbol(), symbol)) {
        return position.getLeverage().intValue();
      }
    }
    //默认1倍杠杆
    return 1;
  }
}
