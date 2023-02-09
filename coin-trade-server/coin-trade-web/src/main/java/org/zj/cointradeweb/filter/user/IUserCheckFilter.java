package org.zj.cointradeweb.filter.user;

import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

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
