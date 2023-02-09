package org.zj.cointradeweb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;

/**
 * @author ZhangJun
 */
public interface TradeFutureCloseOrderMapper extends BaseMapper<TradeFutureCloseOrder> {

  /**
   * 获取这个开仓单的其他平仓单数据
   *
   * @param parentCustomOrderId   开仓单的自定义订单id
   * @param customOrderId 当前这个平仓单的自定义订单id
   * @return p0参数这个开仓单对应的另一个平仓单
   */
  TradeFutureCloseOrder getOtherCloseOrder(@Param("parentCustomOrderId") String parentCustomOrderId
      , @Param("customOrderId") String customOrderId);
}
