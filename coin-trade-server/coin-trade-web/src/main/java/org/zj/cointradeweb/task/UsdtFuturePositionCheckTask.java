package org.zj.cointradeweb.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.zj.cointradeweb.service.OrderService;

/**
 * usdt合约仓位检测，止损止盈单成交后，更新当前的持仓信息
 *
 * @author ZhangJun
 */
@Component
public class UsdtFuturePositionCheckTask {

  @Autowired
  private OrderService orderService;

  /**
   * 定时任务检测止损止盈单是否被成交
   */
  @Scheduled(cron = "0 0/30 * * * ?")
  public void run() {
    orderService.processUsdtFutureCloseOrder();
  }
}
