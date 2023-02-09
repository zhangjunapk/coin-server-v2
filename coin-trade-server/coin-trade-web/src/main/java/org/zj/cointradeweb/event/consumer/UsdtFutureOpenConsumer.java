package org.zj.cointradeweb.event.consumer;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.zj.cointradeweb.service.NoticeServiceImpl;
import org.zj.cointradeweb.service.TradeService;
import org.zj.cointradeweb.event.model.TradeFutureUsdtOpenSuccessVo;

/**
 * usdt合约开仓成功的event消费(来源:本地下单成功后)
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class UsdtFutureOpenConsumer {

  @Autowired
  private NoticeServiceImpl noticeService;
  @Autowired
  private TradeService tradeService;

  /**
   * usdt合约开仓成功，接收本地异步消息
   * 1.更新资金使用比例<br/>
   * 2.检测止盈止损单，下单<br/>
   *
   * @param tradeFutureUsdtOpenSuccessVo
   */
  @EventListener
  public void consumer(TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    log.info("接收到usdt合约订单成交消息,参数:{}", JSON.toJSONString(tradeFutureUsdtOpenSuccessVo));
    //处理订单交易成功
    tradeService.handleFutureOpenOrderSuccess(tradeFutureUsdtOpenSuccessVo);
    //发送企业微信消息通知
    noticeService.sendWechatNotice(tradeFutureUsdtOpenSuccessVo);
    //检测是否需要下单止盈止损
    log.info("检测是否需要下止损止盈单");
    //止盈单下单
    tradeService.processUsdtFutureProfitOrder(tradeFutureUsdtOpenSuccessVo);
    //止损单下单
    tradeService.processUsdtFutureStopOrder(tradeFutureUsdtOpenSuccessVo);
  }

}
