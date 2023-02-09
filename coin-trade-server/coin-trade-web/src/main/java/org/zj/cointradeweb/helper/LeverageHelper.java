package org.zj.cointradeweb.helper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeweb.constant.ExchangeEnum;
import org.zj.cointradeweb.helper.future.usdt.leverage.IUsdtFutureLeverage;

/**
 * @author ZhangJun
 */
@Component
public class LeverageHelper {

  @Autowired
  private List<IUsdtFutureLeverage> usdtFutureLeverageList;

  Map<ExchangeEnum, IUsdtFutureLeverage> map;

  @PostConstruct
  private void init() {
    map = new HashMap<>();
    for (IUsdtFutureLeverage iUsdtFutureLeverage : usdtFutureLeverageList) {
        map.put(iUsdtFutureLeverage.accept(), iUsdtFutureLeverage);

    }
  }

  /**
   * 获取杠杆
   *
   * @param userSecret
   * @param symbol
   * @return
   */
  public Integer getLeverage(UserSecret userSecret, String symbol) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    IUsdtFutureLeverage iUsdtFutureLeverage = map.get(of);
    assert Objects.nonNull(iUsdtFutureLeverage);
    return iUsdtFutureLeverage.getLeverage(userSecret, symbol);
  }

}
