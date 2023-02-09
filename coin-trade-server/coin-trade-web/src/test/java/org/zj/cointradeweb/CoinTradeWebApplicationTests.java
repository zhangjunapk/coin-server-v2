package org.zj.cointradeweb;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.cointradeweb.helper.TradeHelper;
import org.zj.cointradeweb.helper.future.usdt.trade.BinanceFutureUsdtTradeImpl;
import org.zj.cointradeweb.service.OrderService;

@SpringBootTest
class CoinTradeWebApplicationTests {

  @Test
  public void contextLoads() {

  }


  @Autowired
  private TradeHelper tradeHelper;


  @Autowired
  private BinanceFutureUsdtTradeImpl binanceFutureUsdtTrade;

  /**
   * 测试下单
   */
  @Test
  public void order() {
    TradeFutureOpenMq tradeFutureOpenMq = new TradeFutureOpenMq();
    tradeFutureOpenMq.setStrategyCode("test");
    tradeFutureOpenMq.setType("MARKET");
    tradeFutureOpenMq.setPositionSide("LONG");
    tradeFutureOpenMq.setCost(BigDecimal.valueOf(15));
    tradeFutureOpenMq.setSymbol("DOGEUSDT");
    tradeFutureOpenMq.setSide("BUY");
    tradeFutureOpenMq.setProfitRate(BigDecimal.valueOf(0.01D));
    tradeFutureOpenMq.setStopRate(BigDecimal.valueOf(0.01D));
    tradeHelper.tradeUsdtFuture(tradeFutureOpenMq);
  }

  @Autowired
  private OrderService orderService;

  /**
   * 止损止盈单成交检测
   */
  @Test
  public void testStopProfitOrderCheck() {
    orderService.processUsdtFutureCloseOrder();
  }

  /**
   * 检测平仓单是否达到条件，然后进行平仓
   */
  @Test
  public void checkProfitTask() {
    orderService.checkUsdtFutureCloseFailOrder();
  }

  @Test
  public void isFilled(){
    TradeFutureOpenOrder tradeFutureOpenOrder = new TradeFutureOpenOrder();
    tradeFutureOpenOrder.setSymbol("BNBUSDT");
    TradeFutureCloseOrder tradeFutureCloseOrder = new TradeFutureCloseOrder();
    tradeFutureCloseOrder.setCustomOrderId("202301261100004");
    UserSecret userSecret = new UserSecret();
    userSecret.setAk("U3KacwCcNqSjBA7NHSIzMoPhQmfsX5fpeYncx9bIokuIczkJguBWiHfftDTc9oAn");
    userSecret.setSk("bKCCgZrt6xWK8AvrOq2LzWF9ZJU9PFJvyqdJCUOk3nbRpYPimhZ0n6wGxNEx3GaR");
    boolean filledCloseOrder = binanceFutureUsdtTrade
        .isFilledCloseOrder(tradeFutureOpenOrder, tradeFutureCloseOrder, userSecret);
    System.out.println(filledCloseOrder);
  }


}
