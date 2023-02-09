package org.zj.cointradeweb.filter.base;

import org.zj.coin.trade.common.mq.TradeMq;

/**
 * @author ZhangJun
 */

public interface IBaseOrderOpenFilter {
  /**
   * 是否允许进行下单
   *
   * @param param
   * @return
   */
  boolean accept(TradeMq param);
}
