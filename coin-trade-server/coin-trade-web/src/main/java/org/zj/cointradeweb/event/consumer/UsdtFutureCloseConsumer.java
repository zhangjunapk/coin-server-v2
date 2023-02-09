package org.zj.cointradeweb.event.consumer;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.zj.cointradeweb.event.model.TradeFutureUsdtCloseFailVo;
import org.zj.cointradeweb.event.model.TradeFutureUsdtCloseFilledVo;
import org.zj.cointradeweb.event.model.TradeFutureUsdtCloseSuccessVo;
import org.zj.cointradeweb.service.TradeService;

/**
 * usdt合约清仓成功
 *
 * @author ZhangJun
 */
@Component
@Slf4j
public class UsdtFutureCloseConsumer {

  @Autowired
  private TradeService tradeService;

  /**
   * 平仓单成功提交 插入到平仓订单表里面
   *
   * @param param
   */
  @EventListener
  public void process(TradeFutureUsdtCloseSuccessVo param) {
    tradeService.handleFutureCloseOrderSuccess(param);
  }

  /**
   * 平仓单已经填充了 -更改状态 -更新持仓信息
   */
  @EventListener
  public void processCloseOrderFilled(TradeFutureUsdtCloseFilledVo param) {
    log.info("止损止盈单已经被填充，执行后续操作:{}", JSON.toJSONString(param));
    tradeService.handleFutureCloseOrderFilled(param);
  }


  /**
   * 平仓单成交失败，直接挂到redis里面，不断获取价格，然后价格检测，立即平仓
   */
  @EventListener
  public void processFailOrder(TradeFutureUsdtCloseFailVo param) {
    log.info("平仓单成交失败，需要写入到redis,然后不断轮训价格，达到价格，立即平仓");
    tradeService.handleFutureCloseFailOrder(param);
  }

}
