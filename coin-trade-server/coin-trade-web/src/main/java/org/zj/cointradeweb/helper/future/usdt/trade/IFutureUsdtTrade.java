package org.zj.cointradeweb.helper.future.usdt.trade;

import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.cointradeweb.constant.ExchangeEnum;
import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

/**
 * @author ZhangJun
 */
public interface IFutureUsdtTrade {

  boolean doTrade(TradeFutureUsdtVo tradeFutureUsdtVo);

  /**
   * 检测平仓单是否被成交
   *
   * @param tradeFutureCloseOrder
   * @param userSecret
   * @return
   */
  boolean isFilledCloseOrder(TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder, UserSecret userSecret);

  /**
   * 取消平仓单
   *
   * @param tradeFutureOpenOrder
   * @param tradeFutureCloseOrder
   * @param userSecret
   */
  boolean cancelCloseOrder(TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder, UserSecret userSecret);

  ExchangeEnum accept();
}
