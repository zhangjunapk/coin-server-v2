package org.zj.coin.tradeweb.filter.user;

import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;

/**
 * @author ZhangJun
 */
public interface IUserCheckFilter {

  /**
   * 交易用户检测
   *
   * @param param
   * @return
   */
  boolean acceptUsdtFuture(TradeFutureUsdtVo param);
}
