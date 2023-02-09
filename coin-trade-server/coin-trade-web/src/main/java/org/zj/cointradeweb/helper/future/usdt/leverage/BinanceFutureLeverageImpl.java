package org.zj.cointradeweb.helper.future.usdt.leverage;

import com.binance.client.RequestOptions;
import com.binance.client.SyncRequestClient;
import com.binance.client.model.trade.AccountInformation;
import com.binance.client.model.trade.Position;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeweb.constant.ExchangeEnum;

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
    SyncRequestClient syncRequestClient = SyncRequestClient
        .create(userSecret.getAk(), userSecret.getSk(), new RequestOptions());
    AccountInformation accountInformation = syncRequestClient.getAccountInformation();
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
