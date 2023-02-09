package org.zj.cointradeweb.mq;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.cointradeweb.helper.TradeHelper;

/**
 * @author ZhangJun
 */
@Component
@Slf4j
public class UsdtFutureComsumer {

  @Autowired
  private TradeHelper tradeHelper;

  /**
   * usdt合约mq消息消费
   *
   * @param
   */
  @RabbitListener(queues = "future-usdt-open")
  public void process(String message) {
    log.info("开仓消息:{}",message);
    if(StringUtils.isBlank(message)){
      log.info("开仓消息为空，不交易");
      return;
    }
    TradeFutureOpenMq tradeFutureOpenMq = JSON.parseObject(message, TradeFutureOpenMq.class);
    log.info("usdt合约开仓，参数:{}", message);
    tradeHelper.tradeUsdtFuture(tradeFutureOpenMq);
  }
}
