package org.zj.cointradeweb.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.zj.cointradeweb.service.OrderService;

/**
 * 自动平仓任务，限价止损止盈单有数量限制，本地redis实时检测价格，手动平仓
 *
 * @author ZhangJun
 */
@Component
public class AutoClosePositionTask {

  @Autowired
  private OrderService orderService;

  /**
   * 从redis中获取清仓失败的订单，定时检测价格是否达到条件，进行清仓
   */
  @Scheduled(cron = "0 0/1 * * * ?")
  public void process() {
    //处理usdt合约平仓失败的订单
    orderService.checkUsdtFutureCloseFailOrder();
  }
}
